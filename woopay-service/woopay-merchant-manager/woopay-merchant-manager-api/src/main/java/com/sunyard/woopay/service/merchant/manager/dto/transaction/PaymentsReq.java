package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class PaymentsReq {
	private String outOrderNo;
	private String amount;
	private String payBalanceAcctId;
	private String recvBalanceAcctId;
	private String password;
}
