package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class GuaranteePaymentsQueryRes {
	private String guaranteePaymentId;
	private String outOrderNo;
	private String status;
	private String reason;
	private String createdAt;
	private String finishedAt;
	private int amount;
	private int conirmedamount;
	private int refundedAmount;
	private String payBalanceAcctId;
	private String recvBalanceAcctId;

}
