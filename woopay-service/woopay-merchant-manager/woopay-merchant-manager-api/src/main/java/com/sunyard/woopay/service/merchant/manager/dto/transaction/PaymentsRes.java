package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class PaymentsRes {
	private String paymentId;
	private String status;
	private String payBalanceAcctId;
	private String recvBalanceAcctId;
	private String password;
}
