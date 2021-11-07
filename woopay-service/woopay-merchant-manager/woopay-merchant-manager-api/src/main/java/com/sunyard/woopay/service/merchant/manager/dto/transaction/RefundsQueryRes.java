package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class RefundsQueryRes {
	private String refundId;
	private String outOrderNo;
	private String amount;
	private String origTradeId;
	private String origOutOrderNo;
	private String status;
	private String reason;
	private String createdAt;
	private String finishedAt;
}
