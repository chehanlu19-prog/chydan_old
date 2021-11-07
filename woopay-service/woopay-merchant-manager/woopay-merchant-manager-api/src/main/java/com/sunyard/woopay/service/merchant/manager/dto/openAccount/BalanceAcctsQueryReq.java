package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class BalanceAcctsQueryReq {
	private String balanceAcctId;
	private String cusId;
	private String mchId;
}
