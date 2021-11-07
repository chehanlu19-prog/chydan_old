package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class BalanceAcctsResetReq {
	private String balanceAcctId;
	private String smsCode;
	private String newPassword;

}
