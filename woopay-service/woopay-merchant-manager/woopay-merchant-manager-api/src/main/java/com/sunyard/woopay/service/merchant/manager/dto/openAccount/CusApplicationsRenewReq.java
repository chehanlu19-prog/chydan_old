package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

import java.util.Map;

@Data
public class CusApplicationsRenewReq {
	private String cusId;
	private String outRequestNo;
	private Map<String, String> idCard;
	private String mobileNumber;
	private Map<String, String> settleAcct;
	private String smsCode;
}
