package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustomerCreditQuotaReqDto;
import com.sunyard.woopay.credit.dto.req.MerchantCreditQuotaReqDto;
import com.sunyard.woopay.credit.dto.resp.CustomerCreditQuotaRespDto;
import com.sunyard.woopay.credit.dto.resp.MerchantCreditQuotaRespDto;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;
import com.sunyard.woopay.service.core.service.UserQuotaService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

import static org.apache.commons.lang.StringUtils.isNotEmpty;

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
    private CoreOrganInfoMapper coreOrganInfoMapper;

	@Resource
	private WoopayOrderFeign woopayOrderFeign;

    @Override
    public ApiRespDto<UserQuotaResultDto> apply(ApiReqDto<UserQuotaDto> apiReqDto) {
		log.info("用户授信 请求参数 {}", JSONObject.toJSONString(apiReqDto));
		//校验参数
		apiReqDto.validateParam();
		UserQuotaDto quotaDto = apiReqDto.getContent();
		quotaDto.validateParam();

		//根据订单号查询订单金额
//		String amt = orderLogPayMapper.queryAmtByOrderId(quotaDto.getOrderId());
		PayOrderQueryRespDto payOrderQueryRespDto = null;
		if (quotaDto.getOrderId() != null) {
			PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(quotaDto.getOrderId());
			R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
			payOrderQueryRespDto = ConvertUtils.convertData(r.getData(), PayOrderQueryRespDto.class);

		}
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
			if (payOrderQueryRespDto != null && payOrderQueryRespDto.getPayAmt() != null){
				reqDto.setOrderAmout(payOrderQueryRespDto.getPayAmt().toPlainString());
			}
			if (isNotEmpty(quotaDto.getOrderId())) {
				PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
				payOrderUpdateReqDto.setOrderId(quotaDto.getOrderId());
				payOrderUpdateReqDto.setCustomerId(quotaDto.getUserId());
				payOrderUpdateReqDto.setCustomerName(customerInf.getCustomerName());
				payOrderUpdateReqDto.setDevcInfo(JSONUtil.toJsonStr(quotaDto.getDevcInfo()));
				woopayOrderFeign.updateById(payOrderUpdateReqDto);
			}
			log.info("客户额度授信 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
			result = intoFeign.customerCreditQuota(reqDto);
			log.info("客户额度授信 信贷中心返回结果{}", JSONUtil.toJsonStr(result));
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
			log.info("商户额度授信 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
			result = intoFeign.merchantCreditQuota(reqDto);
			log.info("商户额度授信 信贷中心返回结果{}", JSONUtil.toJsonStr(result));
		}
		if (result.isSuccess()) {
			UserQuotaResultDto quotaResult = new UserQuotaResultDto();
			if ("M".equals(quotaDto.getApplyType())) {
				MerchantCreditQuotaRespDto merchantCreditQuotaRespDto =
						ConvertUtils.convertData(result.getData(), MerchantCreditQuotaRespDto.class);
				quotaResult.setUsableQuota(merchantCreditQuotaRespDto.getUsableQuota());
				quotaResult.setDefaultQuota(merchantCreditQuotaRespDto.getDefaultQuota());
				quotaResult.setCanStage(merchantCreditQuotaRespDto.getCanStage());
			} else if ("C".equals(quotaDto.getApplyType())) {
				CustomerCreditQuotaRespDto customerCreditQuotaRespDto =
						ConvertUtils.convertData(result.getData(), CustomerCreditQuotaRespDto.class);
				quotaResult.setUsableQuota(customerCreditQuotaRespDto.getUsableQuota());
				quotaResult.setDefaultQuota(customerCreditQuotaRespDto.getDefaultQuota());
				quotaResult.setCanStage(customerCreditQuotaRespDto.getCanStage());
			}
			quotaResult.setResult("S");
			quotaResult.setResultMsg("查询成功");
			if ("Y".equals(quotaResult.getCanStage())) {
				// 判断可用额度
				iscanStage(quotaResult, payOrderQueryRespDto);
			}
			if ("N".equals(quotaResult.getCanStage())) {
				PayOrderUpdateReqDto reqDto = new PayOrderUpdateReqDto();
				BeanUtil.copyProperties(payOrderQueryRespDto,reqDto);
				reqDto.setDevcInfo(JSONUtil.toJsonStr(quotaDto.getDevcInfo()));
				reqDto.setOrderPayAmt(payOrderQueryRespDto.getOrderSumAmt());
				reqDto.setBizType("00");
				woopayOrderFeign.updateById(reqDto);
			}
			return ApiRespDto.success(ResponseDto.successResp(quotaResult));

		} else if (result.isFail()) {
			return ApiRespDto.success(ResponseDto.successResp(
					new ApiRespContentDto("F",
							"授信失败," + ("C".equals(quotaDto.getApplyType()) ? result.getMsg() : result.getMsg()))));
		}
		return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "授信失败")));
    }

	private void iscanStage(UserQuotaResultDto quotaResult, PayOrderQueryRespDto payOrderQueryRespDto) {
		BigDecimal bigUsableQuota = new BigDecimal(quotaResult.getUsableQuota());
		// 需要授信额度
		// TODO 营销金额需要减掉
		BigDecimal needQuato = payOrderQueryRespDto.getOrderSumAmt().subtract(payOrderQueryRespDto.getOrderPayAmt());
		if (bigUsableQuota.compareTo(needQuato) < 0) {
			quotaResult.setCanStage("N");
		}
	}
}
