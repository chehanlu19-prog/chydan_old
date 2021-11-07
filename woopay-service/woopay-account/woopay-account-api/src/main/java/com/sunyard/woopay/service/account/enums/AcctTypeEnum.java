package com.sunyard.woopay.service.account.enums;

import com.google.gson.annotations.SerializedName;
/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 10:59
 */
public enum AcctTypeEnum {
	@SerializedName("basic")
	BASIC(0, "basic"),
	@SerializedName("charge")
	CHARGE(1, "charge"),
	@SerializedName("fee")
	FEE(2, "fee"),
	@SerializedName("deposit")
	DEPOSIT(3, "deposit"),
	@SerializedName("withdrawal")
	WITHDRAWAL(4, "withdrawal"),
	@SerializedName("guarantee")
	GUARANTEE(5, "guarantee"),
	@SerializedName("guarantee")
	ADVANCE(6, "advance"),
	@SerializedName("marketing")
	MARKETING(7, "marketing"),
	@SerializedName("bank_fund")
	BANK_FUND(8, "bank_fund");

	private final Integer code;
	private final String value;

	private AcctTypeEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public AcctTypeEnum getByValue(String value) {
		AcctTypeEnum[] var2 = values();
		int var3 = var2.length;

		for(int var4 = 0; var4 < var3; ++var4) {
			AcctTypeEnum acctType = var2[var4];
			if (acctType.getValue().equals(value)) {
				return acctType;
			}
		}

		return null;
	}

	public Integer getCode() {
		return this.code;
	}

	public String getValue() {
		return this.value;
	}
}
