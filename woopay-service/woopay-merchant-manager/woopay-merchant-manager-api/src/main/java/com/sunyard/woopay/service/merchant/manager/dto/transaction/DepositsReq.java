package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class DepositsReq {
	private String outOrderNo;
	private String amount;
	private String balanceAcctId;
	private String depositType;
	private String paymentType;
	private String paymentTradeNo;
	private String paymentSucceededAt;
}
