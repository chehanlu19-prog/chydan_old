package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class CombinedGuaranteePaymentsReq {
	private String combinedOutOrderNo;
	private String payBalanceAcctId;
	private String password;
	private String guaranteePaymentParams;
}
