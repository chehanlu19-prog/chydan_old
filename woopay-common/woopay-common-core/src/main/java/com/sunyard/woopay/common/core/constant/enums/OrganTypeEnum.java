package com.sunyard.woopay.common.core.constant.enums;

public enum OrganTypeEnum {
	MERCHANT("M", "商户"),
	PLATFORM("P", "平台"),
	FUNDER("F", "资方")
	;

	private String type;

	private String name;

	OrganTypeEnum(String type, String name) {
		this.type = type;
		this.name = name;
	}

	public String getType() {
		return type;
	}

	public String getName() {
		return name;
	}
}
