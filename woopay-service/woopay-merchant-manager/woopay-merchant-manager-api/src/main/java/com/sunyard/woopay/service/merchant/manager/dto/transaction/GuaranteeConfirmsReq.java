package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class GuaranteeConfirmsReq {
	private String outOrderNo;
	private String guaranteePaymentId;
	private int amount;
	private String password;


}
