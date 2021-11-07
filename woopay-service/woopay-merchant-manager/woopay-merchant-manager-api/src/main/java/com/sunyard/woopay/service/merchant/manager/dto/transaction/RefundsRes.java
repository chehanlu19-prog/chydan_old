package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class RefundsRes {
	private String refundId;
	private String outOrderNo;
	private int amount;
	private String origTradeId;
	private String origOutOrderNo;
	private String createdAt;
	private String finishedAt;
	private String status;
	private String reason;
}
