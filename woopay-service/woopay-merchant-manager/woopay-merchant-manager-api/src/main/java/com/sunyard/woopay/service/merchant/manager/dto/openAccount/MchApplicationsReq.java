package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

import java.util.Arrays;
import java.util.Map;

@Data
public class MchApplicationsReq {
	private String outRequestNo;
	private String organizationType;
	private String shortName;
	private Map<String, String> businessLicense;
	private Map<String, String> organizationCert;
	private Map<String, String> taxRegistrationCert;
	private Map<String, String> settleAcct;
	private Map<String, String> legalPersonIdCard;
	private Map<String, String> contactIdCard;

	private String legalPersonMobileNumber;
	private String contactMobileNumber;
	private String contactEmail;
	private Map<String, String> businessInfo;
	private Map<String, String> holdingCompany;
	private Arrays additionImgs;
	private String additionDesc;
	private String password;
}
