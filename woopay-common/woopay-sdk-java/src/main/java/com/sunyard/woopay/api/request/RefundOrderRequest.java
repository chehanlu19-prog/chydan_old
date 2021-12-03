package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.RefundOrderResponse;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import lombok.Data;

/**
 * @ClassName RefundOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 订单退款申请请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 18:26
 * @Version: V1.0
 */
@Data
public class RefundOrderRequest implements WoopayRequestContent<RefundOrderResponse> {

	/**
	 * 来源
	 */
	private String source;

	/**
	 * 操作者编号
	 */
	private String operatorId;

	/**
	 * 操作者名称
	 */
	private String operatorName;

	/**
	 * 原支付订单号
	 */
	private String orderId;

	/**
	 * 原外部支付订单号
	 */
	private String outOrderId;

	/**
	 * 外部退款订单号
	 */
	private String outRfndOrdId;


	/**
	 * 通知地址
	 */
	private String notifyUrl;


	/**
	 * 退款原因
	 */
	private String reason;


	@Override
	public String getTxnCode() {
		return "2007";
	}

	@Override
	public String getUrl() {
		return "/exchange/order/refund";
	}

	@Override
	public Class<RefundOrderResponse> getResponseClass() {
		return RefundOrderResponse.class;
	}

	@Override
	public void validateParam() {
		//必输性校验
		//来源
		if(StringUtils.isEmpty(source)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_REFUND_NO_SOURCE_ERROR);
		}
		//操作者编号
		if( StringUtils.isEmpty(operatorId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_REFUND_NO_OPERATOR_ID_ERROR);
		}
		//原支付订单号和原外部支付订单号必填一个
		if(StringUtils.isEmpty(outOrderId) && StringUtils.isEmpty(orderId)){
			throw new ParamValidateMissException(ParamValidateError.ORI_OUT_ORDER_ID_AND_ORI_ORDER_ID_ERROR);
		}
		//外部退款订单号
		if( StringUtils.isEmpty(outRfndOrdId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_REFUND_NO_OUT_RFUND_ORD_Id_ERROR);
		}
	}
}
