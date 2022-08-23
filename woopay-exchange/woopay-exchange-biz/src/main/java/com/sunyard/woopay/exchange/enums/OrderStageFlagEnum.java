package com.sunyard.woopay.exchange.enums;


import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum OrderStageFlagEnum implements EnumAware {

	FULL_PAY("CAN_STAGE", "可分期商品"),
	CHYDAN_PAY("DIS_STAGE", "禁用分期商品"),

	;

	private String code;
	private String msg;

	private OrderStageFlagEnum(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	/**
	 * 翻译
	 *
	 * @param str
	 * @return
	 */
	public static String getCodeByStr(String str) {

		//0-可分期商品。1-禁用分期商品
		if ("0".equals(str)) {
			return OrderStageFlagEnum.FULL_PAY.getCode();
		} else {
			return OrderStageFlagEnum.CHYDAN_PAY.getCode();
		}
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
