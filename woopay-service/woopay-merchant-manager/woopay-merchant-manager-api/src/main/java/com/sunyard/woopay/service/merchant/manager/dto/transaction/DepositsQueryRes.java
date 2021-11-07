package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class DepositsQueryRes {
	private String depositId;
	private String status;
	private String outOrderNo;
	private String reason;
	private String createdAt;
	private String finishedAt;
	private String amount;
	private String payBalanceAcctId;
	private String recvBalanceAcctId;

}
