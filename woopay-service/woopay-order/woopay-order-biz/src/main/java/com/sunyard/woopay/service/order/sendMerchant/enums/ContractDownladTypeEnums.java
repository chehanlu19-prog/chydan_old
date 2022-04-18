package com.sunyard.woopay.service.order.sendMerchant.enums;

public enum ContractDownladTypeEnums implements EnumAware {
	DOWN_SUCCESS("02", "下载成功"),
	DOWN_FAIL("01", "下载失败"),
	;

	private String code;
	private String msg;

	ContractDownladTypeEnums(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return msg;
	}
}
