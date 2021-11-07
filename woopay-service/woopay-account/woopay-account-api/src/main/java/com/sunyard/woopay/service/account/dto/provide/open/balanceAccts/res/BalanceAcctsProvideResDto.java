package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res;

import lombok.Data;

@Data
public class BalanceAcctsProvideResDto {
	/**
	 *平台订单号
	 */
	private String outRequestNo;
	/**
	 *个人用户 ID
	 */
	private String cusId;
	/**
	 *二级商户 ID
	 */
	private String mchId;
	/**
	 *电子账簿 ID
	 */
	private String balanceAcctId;
	/**
	 *电子账簿账簿号
	 */
	private String relAcctNo;
}
