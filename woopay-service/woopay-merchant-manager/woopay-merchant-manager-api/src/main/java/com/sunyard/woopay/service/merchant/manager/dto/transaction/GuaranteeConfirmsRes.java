package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class GuaranteeConfirmsRes {
	private String guaranteeConfirmId;
	private String guaranteePaymentId;
	private String status;
	private int amount;
	private String password;
	private String createdAt;
	private String finishedAt;
}
