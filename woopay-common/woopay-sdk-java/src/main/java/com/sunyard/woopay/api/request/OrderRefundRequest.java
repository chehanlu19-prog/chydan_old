package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.OrderRefundResponse;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 订单退款请求参数
 * @date 2021-03-31 19:12:32
 * @Version 1.0
 */
@Data
public class OrderRefundRequest implements WoopayRequestContent<OrderRefundResponse> {

	/**
	 * 请求退款单号
	 */
	private String reqRefOrdId;

	/**
	 * 收款方用户号
	 */
	private String sellerId;

	/**
	 * 商户请求订单号
	 */
	private String mchOrdId;

	/**
	 * 商户支付订单号
	 */
	private String mchPayOrdId;

	/**
	 * 退款原因
	 */
	private String reason;

	/**
	 * 退款金额
	 */
	private BigDecimal refAmt;


	@Override
	public String getTxnCode() {
		return "TS0005";
	}

	@Override
	public String getUrl() {
		return "/trade/refund";
	}

	@Override
	public Class<OrderRefundResponse> getResponseClass() {
		return OrderRefundResponse.class;
	}

	@Override
	public void validateParam() {

	}
}
