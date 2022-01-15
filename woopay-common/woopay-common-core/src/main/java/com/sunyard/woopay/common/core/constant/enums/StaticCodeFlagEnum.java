package com.sunyard.woopay.common.core.constant.enums;

public enum StaticCodeFlagEnum {
	GENERATED("1","已生成"),
	NOT_GENERATE("0", "未生成");

	private String flag;

	private String desc;

	StaticCodeFlagEnum(String flag, String desc) {
		this.flag = flag;
		this.desc = desc;
	}

	public String getFlag() {
		return flag;
	}

	public String getDesc() {
		return desc;
	}
}
