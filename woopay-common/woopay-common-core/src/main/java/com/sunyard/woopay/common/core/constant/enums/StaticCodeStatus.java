package com.sunyard.woopay.common.core.constant.enums;

public enum StaticCodeStatus {
	OPEN("00", "正常"),
	CLOSE("01", "关闭")
	;

	private String code;

	private String statusDesc;

	StaticCodeStatus(String code, String statusDesc) {
		this.code = code;
		this.statusDesc = statusDesc;
	}

	public String getCode() {
		return code;
	}

	public String getStatusDesc() {
		return statusDesc;
	}
}
