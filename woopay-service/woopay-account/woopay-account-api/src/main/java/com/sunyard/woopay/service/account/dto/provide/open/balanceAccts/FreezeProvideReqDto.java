package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts;

import lombok.Data;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 14:16
 */
@Data
public class FreezeProvideReqDto {
	/**
	 *平台订单号
	 */
	private String outRequestNo;
	/**
	 *电子账簿 ID
	 */
	private String balanceAcctId;
	/**
	 *冻结/解冻
	 */
	private String freeze;
}
