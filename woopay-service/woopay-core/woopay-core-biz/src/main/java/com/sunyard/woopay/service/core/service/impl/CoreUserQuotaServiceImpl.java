package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustomerCreditQuotaReqDto;
import com.sunyard.woopay.credit.dto.req.MerchantCreditQuotaReqDto;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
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
import java.math.BigDecimal;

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

		//根据订单号查询订单金额
//		String amt = orderLogPayMapper.queryAmtByOrderId(quotaDto.getOrderId());
		OrderLogPay orderLogPay = orderLogPayMapper.selectById(quotaDto.getOrderId());

		R result = null;
		if ("C".equals(quotaDto.getApplyType())) {
			//根据用户号查询客户信息
			CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(quotaDto.getUserId());
			if (customerInf == null) {
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "客户信息不存在客户信息不存在")));
			}
			//证件信息
			JSONObject idCardJson = JSONObject.parseObject(customerInf.getIdCardInfo());
			if (idCardJson == null) {
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "用户证件信息为空")));
			}
			if ("01".equals(customerInf.getRealNameStatus())) {
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "实名认证未通过，无法进行用户授信")));
			}
			if ("01".equals(customerInf.getFaceRecognition())) {
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "人脸识别未通过，无法进行用户授信")));
			}
			CustomerCreditQuotaReqDto reqDto = new CustomerCreditQuotaReqDto();
			reqDto.setCustomerId(quotaDto.getUserId());
			reqDto.setCustomerName(idCardJson.getString("name"));
			reqDto.setIdNo(idCardJson.getString("idNo"));
			reqDto.setPhoneNumber(customerInf.getPhoneNumber());
			reqDto.setOrderId(quotaDto.getOrderId());
			if (orderLogPay != null && orderLogPay.getPayAmt() != null){
				reqDto.setOrderAmout(orderLogPay.getPayAmt().toPlainString());
			}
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
		if (result.isSuccess()) {
			UserQuotaResultDto quotaResult = new UserQuotaResultDto();
			quotaResult.setResult("S");
			quotaResult.setResultMsg("查询成功");
			JSONObject quotaJson = (JSONObject) JSONObject.toJSON(result.getData());
			//可用额度
			quotaResult.setUsableQuota(quotaJson.getString("usableQuota"));
			//默认额度
			quotaResult.setDefaultQuota(quotaJson.getString("defaultQuota"));
			//是否分期
			String iscanStage = iscanStage(quotaJson.getString("usableQuota"), orderLogPay);
			if ("N".equals(iscanStage)) {
				OrderLogPay updatePo = new OrderLogPay();
				BeanUtil.copyProperties(orderLogPay, updatePo);
				updatePo.setOrderPayAmt(orderLogPay.getOrderSumAmt());
				updatePo.setBizType("00");
				orderLogPayMapper.updateById(updatePo);
			}
			quotaResult.setCanStage(iscanStage);
			return ApiRespDto.success(ResponseDto.successResp(quotaResult));

		} else if (result.isFail()) {
			return ApiRespDto.success(ResponseDto.successResp(
					new ApiRespContentDto("F",
							"授信失败," + ("C".equals(quotaDto.getApplyType()) ? "客户已授信" : "商户已授信"))));
		}
		return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "授信失败")));
    }

	private String iscanStage(String usableQuota, OrderLogPay orderLogPay) {
		if (orderLogPay == null || orderLogPay.getPayAmt() == null) {
			return "Y";
		}
		BigDecimal bigUsableQuota = new BigDecimal(usableQuota);
		// 需要授信额度
		// TODO 营销金额需要减掉
		BigDecimal needQuato = orderLogPay.getOrderSumAmt().divide(orderLogPay.getOrderPayAmt());
		if (bigUsableQuota.compareTo(needQuato) >= 0) {
			return "Y";
		}
		return "N";
	}
}
