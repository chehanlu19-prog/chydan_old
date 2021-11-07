package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class GuaranteePaymentsReq {
	private String outOrderNo;
	private int amount;
	private String payBalanceAcctId;
	private String recvBalanceAcctId;
	private String password;

}
