package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class GuaranteePaymentsRes {
	private String guaranteePaymentId;
	private int status;
	private String reason;
	private String createdAt;
	private String finishedAt;
	private String payBalanceAcctId;
	private String recvBalanceAcctId;
}
