package com.sunyard.woopay.exchange.enums;


import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum OrderType implements EnumAware {

	FULL_PAY("FULL_PAY","全款付"),
	CHYDAN_PAY("CHYDAN_PAY","四次付"),

	;

	private String code;
	private String msg;

	private OrderType(String code , String msg){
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
