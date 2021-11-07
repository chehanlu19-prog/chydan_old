package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class RefundsReq {
	private String outOrderNo;
	private String amount;
	private String origTradeId;
}
