package com.sunyard.woopay.service.core.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustomerCreditQuotaReqDto;
import com.sunyard.woopay.credit.dto.req.MerchantCreditQuotaReqDto;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;
import com.sunyard.woopay.service.core.service.UserQuotaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @description: 用户授信ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:33
 **/
@Slf4j
@Service
public class CoreUserQuotaServiceImpl implements UserQuotaService {

	@Resource
	private IntoFeign intoFeign;

    @Autowired
    private CoreCustomerInfMapper coreCustomerInfMapper;

    @Autowired
    private OrderLogPayMapper orderLogPayMapper;

    @Autowired
    private CoreOrganInfoMapper coreOrganInfoMapper;

    @Override
    public ApiRespDto<UserQuotaResultDto> apply(ApiReqDto<UserQuotaDto> apiReqDto) {
		//校验参数
		apiReqDto.validateParam();
		UserQuotaDto quotaDto = apiReqDto.getContent();
		quotaDto.validateParam();
		R result = null;
		if ("C".equals(quotaDto.getApplyType())) {
			//根据用户号查询客户信息
			CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(quotaDto.getUserId());
			if (customerInf == null) {
				throw new OrderPayDealException("FAIL","客户信息不存在");
			}
			//证件信息
			JSONObject idCardJson = JSONObject.parseObject(customerInf.getIdCardInfo());
			if (idCardJson == null) {
				throw new OrderPayDealException("FAIL","用户证件信息为空");
			}
			if ("01".equals(customerInf.getFaceRecognition())) {
				throw new OrderPayDealException("FAIL", "人脸识别未通过，无法进行用户授信");
			}
			CustomerCreditQuotaReqDto reqDto = new CustomerCreditQuotaReqDto();
			reqDto.setCustomerId(quotaDto.getUserId());
			reqDto.setCustomerName(idCardJson.getString("name"));
			reqDto.setIdNo(idCardJson.getString("idNo"));
			reqDto.setPhoneNumber(customerInf.getPhoneNumber());
			reqDto.setOrderId(quotaDto.getOrderId());
			//根据订单号查询订单金额
			String amt = orderLogPayMapper.queryAmtByOrderId(quotaDto.getOrderId());
			reqDto.setOrderAmout(amt);
			result = intoFeign.customerCreditQuota(reqDto);
		} else if ("M".equals(quotaDto.getApplyType())) {
			CoreOrganInfo merchantInfo = coreOrganInfoMapper.selectById(quotaDto.getUserId());
			MerchantCreditQuotaReqDto reqDto = new MerchantCreditQuotaReqDto();
			reqDto.setMerchantId(quotaDto.getUserId());
			reqDto.setMerchantName(merchantInfo.getName());
			reqDto.setLevel(merchantInfo.getLevel());
			reqDto.setStarLevel(merchantInfo.getStarLevel());
			CoreOrganInfo funderInfo = coreOrganInfoMapper.selectById(quotaDto.getFunderId());
			reqDto.setFunderId(quotaDto.getFunderId());
			reqDto.setFunderName(funderInfo.getName());
			result = intoFeign.merchantCreditQuota(reqDto);
		}
		if (result != null && result.getCode() == 0) {
			UserQuotaResultDto quotaResult = new UserQuotaResultDto();
			quotaResult.setResult("S");
			quotaResult.setResultMsg("查询成功");
			JSONObject jsonObject = (JSONObject) JSONObject.toJSON(result.getData());
			if(jsonObject.getInteger("code")==0){
				JSONObject quotaJson = jsonObject.getJSONObject("data");
				//可用额度
				quotaResult.setUsableQuota(quotaJson.get("usableQuota"));
				//默认额度
				quotaResult.setDefaultQuota(quotaJson.get("defaultQuota"));
				//TODO 缺少是否分期
				return ApiRespDto.success(ResponseDto.successResp(quotaResult));
			}else if (jsonObject.getInteger("code")==1){
				return ApiRespDto.success(ResponseDto.successResp(
						new ApiRespContentDto("F",
								"授信失败,"+("C".equals(quotaDto.getApplyType())?"客户已授信":"商户已授信"))));
			}
		}
		return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "授信失败")));
    }
}
