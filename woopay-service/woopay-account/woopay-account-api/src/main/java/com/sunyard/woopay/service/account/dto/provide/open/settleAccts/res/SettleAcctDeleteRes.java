package com.sunyard.woopay.service.account.dto.provide.open.settleAccts.res;

import lombok.Data;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/30 14:19
 */
@Data
public class SettleAcctDeleteRes {
	/**
	 *绑定账户编号
	 */
	private String settleAcctId;
	/**
	 *是否删除成功
	 */
	private boolean isDeleted;
}
