package com.sunyard.woopay.service.account.dto.provide.open.settleAccts;

import lombok.Data;

@Data
public class SettleAcctsProvideReqDto {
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
	 *银行账户类型
	 */
	private String bankAcctType;
	/**
	 *开户银行编码
	 */
	private String bankCode;
	/**
	 *开户银行省市编码
	 */
	private String bankAddressCode;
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
	 * 短信验证码
	 */
	private String smsCode;
}
