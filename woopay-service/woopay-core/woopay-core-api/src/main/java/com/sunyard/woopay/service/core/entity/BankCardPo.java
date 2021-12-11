package com.sunyard.woopay.service.core.entity;


import lombok.Data;

@Data
public class BankCardPo {
	/**
	 * 银行卡信息
	 */
	private String BankID;
	private String UserID;
	private String BankCity;
	private String CNAPSCode;
	private String BranchName;
	private String BindingTxSN;
	private String BankCardType;
	private String BankProvince;
	private String OperationFlag;
	private String BankPhoneNumber;
	private String BankAccountNumber;
}
