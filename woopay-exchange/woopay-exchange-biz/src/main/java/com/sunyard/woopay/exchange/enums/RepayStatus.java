package com.sunyard.woopay.exchange.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum RepayStatus implements EnumAware {


	WAIT_REPAY("WAIT_REPAY", "待还款"),
	REPAY_ING("REPAY_ING", "还款中"),
	REPAY_SUCC("REPAY_SUCC", "还款成功"),
	REPAY_FAIL("REPAY_FAIL", "还款失败"),
	REPAY_CANCEL("REPAY_CANCEL", "订单关闭");

	private String code;
	private String msg;

	private RepayStatus(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public static RepayStatus get(String code) {
		RepayStatus[] items = RepayStatus.values();
		for (RepayStatus item : items) {
			if (item.getCode().equals(code)) {
				return item;
			}
		}
		return null;
	}

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return msg;
	}

	public static String getMsg(String code) {
		for (RepayStatus c : RepayStatus.values()) {
			if (c.code.equals(code)) {
				return c.msg;
			}
		}
		return null;
	}
}
