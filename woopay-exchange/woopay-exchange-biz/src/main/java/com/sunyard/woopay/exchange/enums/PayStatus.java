package com.sunyard.woopay.exchange.enums;


import com.sunyard.woopay.common.core.util.MapUtils;
import com.sunyard.woopay.common.core.util.enums.EnumAware;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付状态
 */
public enum PayStatus implements EnumAware {
	WAIT("WAIT","待处理"),
	PROCESSING("PROCESSING","处理中"),
	SUCESS("SUCESS","交易成功"),
	CANCEL("CANCEL","交易取消"),
	CLOSED("CLOSED","交易关闭"),
	FAILED("FAIL","交易失败");

	private String code;
	private String msg;
	private static Map<String, PayStatus> map;

	PayStatus(String code , String msg){
		this.code = code;
		this.msg = msg;
		put(code, this);
	}

	public static void put(String code, PayStatus payStatus) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, payStatus);
	}

	public static PayStatus get(String code) {
		return map.get(code);
	}


	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return null;
	}

	public static String getMsg(String code) {
		for (PayStatus c : PayStatus.values()) {
			if (c.code.equals(code)) {
				return c.msg;
			}
		}
		return null;
	}

}
