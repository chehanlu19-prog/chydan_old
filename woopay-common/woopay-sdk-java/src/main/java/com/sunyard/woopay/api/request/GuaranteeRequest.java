package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.GuaranteeResponse;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 担保交易确认请求参数
 * @date 2021-04-01 15:22:51
 * @Version 1.0
 */
@Data
public class GuaranteeRequest implements WoopayRequestContent<GuaranteeResponse> {

	/**
	 * 确认结算请求流水号
	 */
	private String reqConfirmId;
	/**
	 * 收款方用户号
	 */
	private String sellerId;
	/**
	 * 商户订单号
	 */
	private String mchOrdId;
	/**
	 * 商户支付订单号
	 */
	private String mchPayOrdId;

	@Override
	public String getTxnCode() {
		return "TS0007";
	}

	@Override
	public String getUrl() {
		return "/trade/settle/confirm";
	}

	@Override
	public Class<GuaranteeResponse> getResponseClass() {
		return GuaranteeResponse.class;
	}

	@Override
	public void validateParam() {

	}
}
