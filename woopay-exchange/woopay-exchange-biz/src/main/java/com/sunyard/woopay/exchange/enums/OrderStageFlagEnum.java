package com.sunyard.woopay.exchange.enums;


import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum OrderStageFlagEnum implements EnumAware {

	CAN_STAGE("CAN_STAGE", "0", "可分期商品"),
	DIS_STAGE("DIS_STAGE", "1", "禁用分期商品"),

	;

	private String code;
	private String oldCode;
	private String msg;

	private OrderStageFlagEnum(String code, String oldCode, String msg) {
		this.code = code;
		this.oldCode = oldCode;
		this.msg = msg;
	}

	/**
	 * 翻译:默认是可分期，如果是禁止分期，则返回禁止分期。（兼容新老枚举）
	 *
	 * @param str
	 * @return
	 */
	public static String getCodeByStr(String str) {

		//0-可分期商品。1-禁用分期商品
		if (OrderStageFlagEnum.DIS_STAGE.getOldCode().equals(str)
				|| OrderStageFlagEnum.DIS_STAGE.getCode().equals(str)) {
			return OrderStageFlagEnum.DIS_STAGE.getCode();
		} else {
			return OrderStageFlagEnum.CAN_STAGE.getCode();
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

	public String getOldCode() {
		return oldCode;
	}
}
