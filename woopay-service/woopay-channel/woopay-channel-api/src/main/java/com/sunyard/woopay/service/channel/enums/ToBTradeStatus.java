package com.sunyard.woopay.service.channel.enums;


/**
 * @author hongfu
 * @version 1.0
 * @date 2021/7/8 10:53
 */
public enum ToBTradeStatus {
	NO_PAY("10", "I"),
	WAIT_PAY("15", "P"),
	HAD_PAY("20", "S"),
	FALSE_PAY("40", "F");

	String code;
	String msg;

	ToBTradeStatus(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public String value() {
		return code;
	}

	public String code() {
		return code;
	}

	public String msg() {
		return msg;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	/**
	 * 根据code获取value
	 *
	 * @param code
	 * @return java.lang.String
	 * @author caodaoqiang
	 * @date 2019/6/4 18:20
	 */
	public static String getValueByCode(String code) {
		for (ToBTradeStatus toBTradeStatus : ToBTradeStatus.values()) {
			if (code.equals(toBTradeStatus.getCode())) {
				return toBTradeStatus.getMsg();
			}
		}
		return null;
	}
}
