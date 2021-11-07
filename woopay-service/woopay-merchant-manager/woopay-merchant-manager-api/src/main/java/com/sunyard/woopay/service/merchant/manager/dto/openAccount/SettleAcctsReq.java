package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class SettleAcctsReq {
	private String outRequestNo;
	private String cusId;
	private String mchId;
	private String bankAcctType;
	private String bankCode;
	private String bankAddressCode;
	private String bankBranchCode;
	private String bankAcctNo;
}
