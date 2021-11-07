package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res;

import lombok.Data;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 14:28
 */
@Data
public class BalanceAcctDeleteRespDto {
	/**
	 *电子账簿 ID
	 */
	private String balanceAcctId;
	/**
	 *是否注销成功
	 */
	private boolean isDeleted;
}
