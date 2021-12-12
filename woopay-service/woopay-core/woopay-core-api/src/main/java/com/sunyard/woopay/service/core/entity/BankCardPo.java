package com.sunyard.woopay.service.core.entity;


import lombok.Data;

@Data
public class BankCardPo {
	/**
	 * 银行卡信息
	 */
	private String bankID;
	private String userID;
	private String bankCity;
	private String cnapsCode;
	private String branchName;
	private String bindingTxSN;
	private String bankCardType;
	private String bankProvince;
	private String operationFlag;
	private String bankPhoneNumber;
	private String bankAccountNumber;
}
