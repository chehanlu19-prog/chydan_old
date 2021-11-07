package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class FreezeQueryReq {
	private String balanceAcctFreezeId;
	private String outRequestNo;
}
