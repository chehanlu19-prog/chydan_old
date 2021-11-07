package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.RefundOrderQueryResponse;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 退款订单查询请求参数
 * @date 2021-04-01 15:20:47
 * @Version 1.0
 */
@Data
public class RefundOrderQueryRequest  implements WoopayRequestContent<RefundOrderQueryResponse> {

	/**
	 * 请求退款订单号
	 */
	private String reqRefOrdId;

	/**
	 * 退款订单号
	 */
	private String refOrdId;

	/**
	 * 收款方用户号
	 */
	private String sellerId;

	@Override
	public String getTxnCode() {
		return "TS0012";
	}

	@Override
	public String getUrl() {
		return "/trade/refund/query";
	}

	@Override
	public Class<RefundOrderQueryResponse> getResponseClass() {
		return RefundOrderQueryResponse.class;
	}

	@Override
	public void validateParam() {

	}
}
