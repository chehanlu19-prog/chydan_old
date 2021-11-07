package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class BalanceAcctsReq {
	private String outRequestNo;
	private String cusId;
	private String mchId;
	private String password;
}
