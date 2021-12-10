package com.sunyard.woopay.service.core.entity;

import lombok.Data;

/**
 * 个体工商户经营者证件信息
 */
@Data
public class RetailerCertPo {

	private String ManagerName;
	private String ManagerIssDate;
	private String ManagerExpiryDate;
	private String ManagerOccupation;
	private String ManagerCredentialType;
	private String ManagerCredentialNumber;
	private String ManagerCredentialAddress;
}
