package com.sunyard.woopay.service.core.entity;

import lombok.Data;

/**
 * 法人证件信息
 */
@Data
public class LegalPersonPo {
	private String Controller;
	private String Shareholder;
	private String LegalPersonName;
	private String LegalPersonEmail;
	private String LegalPersonIssDate;
	private String LegalCredentialType;
	private String LegalCredentialNumber;
	private String LegalPersonExpiryDate;
	private String LegalPersonContactNumber;
}
