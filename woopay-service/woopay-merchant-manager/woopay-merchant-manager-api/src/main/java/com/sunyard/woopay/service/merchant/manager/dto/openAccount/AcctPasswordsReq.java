package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class AcctPasswordsReq {
	private String balanceAcctId;
	private String originalPassword;
	private String newPassword;
}
