package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

import java.lang.reflect.Array;

@Data
public class CombinedGuaranteeDepositsReq {
	private String combinedOutOrderNo;
	private String depositType;
	private String paymentType;
	private String paymentTradeNo;
	private String paymentSucceededAt;
	private Array guaranteeDepositParams;
	private String amount;
	private String balanceAcctId;
	private String outOrderNo;

}
