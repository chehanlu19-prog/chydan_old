package com.sunyard.woopay.service.channel.enums;


/**
 * @author hongfu
 * @version 1.0
 * @date 2021/7/8 10:53
 */
public enum ToBRefStatus {
	NO_PAY("10", "I"),
	WAIT_PAY("30", "P"),
	HAD_PAY("40", "S"),
	FALSE_PAY("20", "F");

	String code;
	String msg;

	ToBRefStatus(String code, String msg) {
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
		for (ToBRefStatus toBTradeStatus : ToBRefStatus.values()) {
			if (code.equals(toBTradeStatus.getCode())) {
				return toBTradeStatus.getMsg();
			}
		}
		return null;
	}
}
