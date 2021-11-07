package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class BalanceTransactionsReq {
	private String balanceAcctId;
	private String startAt;
	private String endAt;
	private String page;
	private String size;
	private String tradeId;
}
