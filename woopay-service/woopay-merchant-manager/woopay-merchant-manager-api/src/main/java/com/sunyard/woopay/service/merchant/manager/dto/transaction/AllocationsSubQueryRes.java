package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class AllocationsSubQueryRes {
	private String transferId;
	private String allocationId;
	private String outOrderNo;
	private String payBalanceAcctId;
	private String recvBalanceAcctId;
	private String amount;
	private String status;
	private String reason;
	private String createdAt;
	private String finishedAt;
}
