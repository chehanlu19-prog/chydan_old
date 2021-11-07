package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.BalanceQueryResponse;
import lombok.Data;

/**
 * @author daoq.c
 * @program: woopay
 * @description: 二级商户提现请求参数
 * @date 2021-05-21 09:46:45
 * @Version 1.0
 */
@Data
public class BalanceQueryRequest implements WoopayRequestContent<BalanceQueryResponse> {

	/**
	 * 用户ID
	 */
	private String bizUserId;

	/**
	 * 电子账簿ID
	 */
	private String balanceAcctId;

	@Override
	public String getTxnCode() {
		return "TS0016";
	}

	@Override
	public String getUrl() {
		return "/trade/queryBalance";
	}

	@Override
	public Class<BalanceQueryResponse> getResponseClass() {
		return BalanceQueryResponse.class;
	}

	@Override
	public void validateParam() {

	}
}
