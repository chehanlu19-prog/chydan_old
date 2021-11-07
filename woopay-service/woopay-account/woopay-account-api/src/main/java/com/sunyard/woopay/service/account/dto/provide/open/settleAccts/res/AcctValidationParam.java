package com.sunyard.woopay.service.account.dto.provide.open.settleAccts.res;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 16:08
 * 账户验证信息
 */
@Data
public class AcctValidationParam {
	/**
	 * 验证类型
	 */
	private String type;
	/**
	 *付款户名
	 */
	private String acctName;
	/**
	 *付款账户号
	 */
	private String acctNo;
	/**
	 *汇款金额
	 */
	private Short payAmount;
	/**
	 *收款账户户名
	 */
	private String destAcctNo;
	/**
	 *收款账户账号
	 */
	private String destAcctName;
	/**
	 *收款账户开户银 行联行号
	 */
	private String destAcctBankBranchCode;
	/**
	 *收款账户省市信 息
	 */
	private String destAcctBankAddressCode;
	/**
	 *收款账户备注信 息
	 */
	private String memo;
	/**
	 *账户验证截止时 间
	 */
	private LocalDateTime deadline;
}
