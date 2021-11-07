package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class DepositsRes {
	private String depositId;
	private String status;
	private String reason;
	private String createdAt;
	private String finishedAt;
	private String outOrderNo;
	private int amount;
	private String balanceAcctId;
	private String paymentType;
	private String paymentTradeNo;
	private String paymentSucceededAt;
	private int refundedAmount;
}
