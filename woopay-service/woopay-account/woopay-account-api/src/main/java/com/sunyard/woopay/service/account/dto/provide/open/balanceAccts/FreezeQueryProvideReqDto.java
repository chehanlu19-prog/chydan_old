package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts;

import lombok.Data;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 14:18
 */
@Data
public class FreezeQueryProvideReqDto {
	/**
	 *系统订单号
	 */
	private String balanceAcctFreezeId;
	/**
	 *平台订单号
	 */
	private String outRequestNo;
}
