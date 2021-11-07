package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class CombinedGuaranteeDepositsSubQueryRes {
	private String guaranteeDepositId;
	private String outOrderNo;
	private String balanceAcctId;
	private String amount;
	private String refundedAmount;
	private String confirmedAmount;
	private String status;
	private String reason;
	private String createdAt;
	private String finishedAt;
	private String paymentType;
	private String paymentTradeNo;
	private String paymentSucceededAt;

}
