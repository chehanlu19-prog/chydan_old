package com.sunyard.woopay.service.account.dto.provide.open.settleAccts.res;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 16:07
 */
@Data
public class SettleAcctRes {
	/**
	 * 账户验证状态
	 */
	private String verifyStatus;
	/**
	 *银行账户类型
	 */
	private String bankAcctType;
	/**
	 *开户银行编码
	 */
	private String bankCode;
	/**
	 *
	 */
//	private String name;
	/**
	 *
	 */
//	private String bankAddressCode;
	/**
	 *开户银行联行号
	 */
	private String bankBranchCode;
	/**
	 *银行账号
	 */
	private String bankAcctNo;
	/**
	 *绑定的手机号
	 */
	private String mobileNumber;
	/**
	 *账户验证信息
	 */
	private AcctValidationParam acctValidation;
	/**
	 *绑定账户编号
	 */
	private String settleAcctId;
	/**
	 *平台订单号
	 */
	private String outRequestNo;
	/**
	 *账户验证完成时 间
	 */
	private LocalDateTime acctValidationFinishedAt;
	/**
	 *账户验证失败原 因
	 */
	private String acctValidationFailureMsg;
	/**
	 *自定义参数
	 */
	private Map<String, Object> metadata;
}
