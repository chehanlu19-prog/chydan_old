package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class PaymentsQueryRes {
	private String paymentId;
	private String status;
	private String reason;
	private String createdAt;
	private String finishedAt;
	private String outOrderNo;
	private int amount;
	private int refundedAmount;
	private String payBalanceAcctId;
	private String recvBalanceAcctId;


}
