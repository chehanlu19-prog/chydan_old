package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class CombinedGuaranteeConfirmsReq {
	private String outOrderNo;
	private String guaranteePaymentId;
	private String amount;
	private String transferParams;
}
