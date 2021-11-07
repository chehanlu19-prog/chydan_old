package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class CombinedDepositConfirmsRes {
	private String combinedDepositConfirmId;
	private String guaranteeDepositId;
	private String balanceAcctId;
	private Array outOrderNo;
	private Array amount;
	private Array refundedAmount;
	private Array status;
	private Array reason;
	private Array createdAt;
	private Array finishedAt;

}
