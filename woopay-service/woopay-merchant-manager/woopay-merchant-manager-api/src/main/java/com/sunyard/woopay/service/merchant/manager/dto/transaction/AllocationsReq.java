package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

@Data
public class AllocationsReq {
	private String outOrderNo;
	private String payBalanceAcctId;
	private String transferParams;
	private String recvBalanceAcctId;
	private String amount;
	private String password;
}
