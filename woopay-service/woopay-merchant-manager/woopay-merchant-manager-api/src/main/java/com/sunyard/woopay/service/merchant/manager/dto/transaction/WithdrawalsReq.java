package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class WithdrawalsReq {
	private String outOrderNo;
	private int amount;
	private int serviceFee;
	private String balanceAcctId;
	private String businessType;
	private String bankAcctNo;

	private String bankAcctType;
	private String bankBranchCode;
	private String bankCode;
	private String name;
	private String mobileNumber;
	private String password;
}
