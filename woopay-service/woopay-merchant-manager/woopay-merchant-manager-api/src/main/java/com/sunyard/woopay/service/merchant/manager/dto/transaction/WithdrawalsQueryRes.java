package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class WithdrawalsQueryRes {
	private String withdrawalId;
	private String outOrderNo;
	private String status;
	private String reason;
	private String createdAt;
	private String finishedAt;
	private String amount;
	private String serviceFee;
	private String businessType;
	private String balanceAcctId;
}
