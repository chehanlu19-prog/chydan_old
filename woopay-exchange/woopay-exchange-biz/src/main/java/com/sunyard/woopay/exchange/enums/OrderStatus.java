package com.sunyard.woopay.exchange.enums;

import com.sunyard.woopay.common.core.util.MapUtils;
import com.sunyard.woopay.common.core.util.enums.EnumAware;

import java.util.HashMap;
import java.util.Map;

public enum OrderStatus implements EnumAware {

	WAIT_PAY("WAIT_PAY","待支付"),
	PAY_ING("PAY_ING","支付中"),
	WAIT_REPAY("WAIT_REPAY","待还款"),
	PAY_FAIL("PAY_FAIL","支付失败"),
	PAY_CANCEL("PAY_CANCEL","已取消"),
	REFUND_ING("REFUND_ING","退款中"),
	REFUND_SUCC("REFUND_SUCC","已退款"),
	COMPLET("COMPLET","已结清");

	private String code;
	private String msg;

	private static Map<String, OrderStatus> map;

	OrderStatus(String code , String msg){
		this.code = code;
		this.msg = msg;
		put(code, this);
	}

	public static void put(String code, OrderStatus orderStatus) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, orderStatus);
	}

	public static OrderStatus get(String code) {
		return map.get(code);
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
		for (OrderStatus c : OrderStatus.values()) {
			if (c.code.equals(code)) {
				return c.msg;
			}
		}
		return null;
	}
}
