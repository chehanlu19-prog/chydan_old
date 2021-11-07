package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.OrderQueryResponse;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 订单查询请求参数
 * @date 2021-04-01 15:16:19
 * @Version 1.0
 */
@Data
public class OrderQueryRequest  implements WoopayRequestContent<OrderQueryResponse> {

	/**
	 * 请求订单号
	 */
	private String reqOrdId;

	/**
	 * 支付订单号
	 */
	private String payOrdId;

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


	@Override
	public String getTxnCode() {
		return "TS0011";
	}

	@Override
	public String getUrl() {
		return "/trade/query";
	}

	@Override
	public Class<OrderQueryResponse> getResponseClass() {
		return OrderQueryResponse.class;
	}

	@Override
	public void validateParam() {

	}
}
