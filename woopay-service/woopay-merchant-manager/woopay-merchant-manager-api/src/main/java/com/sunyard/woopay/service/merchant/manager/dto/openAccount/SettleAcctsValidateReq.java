package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class SettleAcctsValidateReq {
	private String settleAcctId;
	private String payAmount;
}
