package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class SettleAcctsQueryReq {
	private String settleAcctId;
	private String outRequestNo;
	private String cusId;
	private String mchId;

}
