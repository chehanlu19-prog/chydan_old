package com.sunyard.woopay.common.core.constant.enums;

public enum OrganStatusEnum {

	NORMAL("00", "正常"),
	CLOSE("01", "关闭"),
	DELETED("02", "注销");

	private String status;

	private String msg;

	OrganStatusEnum(String status, String msg) {
		this.status = status;
		this.msg = msg;
	}

	public String getStatus() {
		return status;
	}

	public String getMsg() {
		return msg;
	}
}
