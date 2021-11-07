package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class FreezeReq {
	private String outRequestNo;
	private String balanceAcctId;
	private String freeze;
}
