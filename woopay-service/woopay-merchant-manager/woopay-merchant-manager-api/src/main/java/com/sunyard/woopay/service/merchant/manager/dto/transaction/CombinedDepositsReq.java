package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class CombinedDepositsReq {
	private String combinedOutOrderNo;
	private String depositType;
	private String paymentType;
	private String paymentTradeNo;
	private String paymentSucceededAt;
	private Array depositParams;
	private String amount;
	private String balanceAcctId;
	private String outOrderNo;

}
