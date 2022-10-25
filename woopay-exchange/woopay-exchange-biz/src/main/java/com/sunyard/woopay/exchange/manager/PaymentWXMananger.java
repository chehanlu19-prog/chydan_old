package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.common.RequesterInfo;
import com.kuye.chydan.service.order.dto.payment.PaymentInfo;
import com.kuye.chydan.service.order.feign.ChydanPaymentFeign;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import com.sunyard.woopay.exchange.dto.payment.PaymentWXReqDto;
import com.sunyard.woopay.exchange.dto.payment.RepaymentWXReqDto;
import com.sunyard.woopay.exchange.enums.TransMessageEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author hanlu.che
 * @date 2022/8/29 11:33
 */
@Service
@Slf4j
public class PaymentWXMananger {

	@Autowired(required = false)
	private ChydanPaymentFeign orderFeign;

	public NewApiRespDto<JSONObject> firstPayWx(NewApiReqDto<PaymentWXReqDto> reqDto){

		PaymentInfo paymentInfo = reqConvert(reqDto);
		SingleResponse<JSONObject> response = orderFeign.firstPayWX(paymentInfo);
		log.info("订单：{}，首款微信支付返回结果：{}。",paymentInfo.getOrderId(),response);
		if( response.isSuccess() ){
			return rspConvert(response);
		}else {
			// 如果是需要转换的错误码，就转换一下msg。否则就直接返回msg。
			return NewApiRespDto.fail(response.getErrCode(), TransMessageEnum.transMsg(response.getErrCode(),response.getErrMessage()));
		}

	}

	/**
	 * 全额微信支付
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<JSONObject> fullPayWx(NewApiReqDto<PaymentWXReqDto> reqDto){

		PaymentInfo paymentInfo = reqConvert(reqDto);
		SingleResponse<JSONObject> response = orderFeign.fullPayWX(paymentInfo);
		log.info("订单：{}，全额微信支付返回结果：{}。",paymentInfo.getOrderId(),response);
		if( response.isSuccess() ){
			return rspConvert(response);
		}else {
			return NewApiRespDto.fail(response.getErrCode(),response.getErrMessage());
		}

	}

	/**
	 * 还款微信支付
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<JSONObject> repaymentWx(NewApiReqDto<RepaymentWXReqDto> reqDto){

		PaymentInfo paymentInfo = RepayReqConvert(reqDto);
		SingleResponse<JSONObject> response = orderFeign.repaymentWX(paymentInfo);
		log.info("还款订单：{}，微信支付返回结果：{}。",paymentInfo.getOrderId(),response);
		if( response.isSuccess() ){
			return rspConvert(response);
		}else {
			return NewApiRespDto.fail(response.getErrCode(),response.getErrMessage());
		}

	}



	/**
	 * 请求信息转换
	 * @param reqDto
	 * @return
	 */
	private static PaymentInfo reqConvert(NewApiReqDto<PaymentWXReqDto> reqDto){
		PaymentInfo paymentInfo = new PaymentInfo();

		BeanUtils.copyProperties(reqDto.getContent(),paymentInfo);
		paymentInfo.setPayAmount(new BigDecimal(reqDto.getContent().getPayAmount()));

		if(StringUtils.isEmpty(paymentInfo.getDeviceInfo().getIp())){
			log.error("订单：{}，首款支付时IP地址不可为空.",paymentInfo.getOrderId());
			throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_DATE_FORMAT,"ip");
		}
		RequesterInfo requesterInfo = new RequesterInfo();
		requesterInfo.setSourceId(reqDto.getSourceId());
		requesterInfo.setSourceType(reqDto.getSourceType());
		requesterInfo.setReqTime(DateUtils.toLocalDateStr(reqDto.getReqTime(),DateUtils.STYLE_FULL));
		paymentInfo.setRequesterInfo(requesterInfo);
		return paymentInfo;
	}

	/**
	 * 还款请求信息转换
	 * @param reqDto
	 * @return
	 */
	private static PaymentInfo RepayReqConvert(NewApiReqDto<RepaymentWXReqDto> reqDto){
		PaymentInfo paymentInfo = new PaymentInfo();

		BeanUtils.copyProperties(reqDto.getContent(),paymentInfo);
		paymentInfo.setPayAmount(new BigDecimal(reqDto.getContent().getPayAmount()));
		paymentInfo.setOrderId(reqDto.getContent().getRepayOrderId());

		if(StringUtils.isEmpty(paymentInfo.getDeviceInfo().getIp())){
			log.error("订单：{}，还款微信支付时IP地址不可为空.",paymentInfo.getOrderId());
			throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_DATE_FORMAT,"ip");
		}
		RequesterInfo requesterInfo = new RequesterInfo();
		requesterInfo.setSourceId(reqDto.getSourceId());
		requesterInfo.setSourceType(reqDto.getSourceType());
		requesterInfo.setReqTime(DateUtils.toLocalDateStr(reqDto.getReqTime(),DateUtils.STYLE_FULL));
		paymentInfo.setRequesterInfo(requesterInfo);
		return paymentInfo;
	}


	/**
	 * 响应信息转换
	 *
	 * @param response
	 * @return
	 */
	private static  NewApiRespDto<JSONObject> rspConvert(SingleResponse<JSONObject> response){
		NewApiRespDto<JSONObject> respDto = new NewApiRespDto<>();
		JSONObject rsp = new JSONObject();
		rsp.put("paymentInfo",response.getData());
		respDto.setCode(response.getErrCode());
		respDto.setMsg(response.getErrMessage());
		respDto.setData(rsp);
		return respDto;
	}


}
