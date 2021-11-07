package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 异步监听处理操作功能枚举
 * @date 2021-04-12 20:30:07
 * @Version 1.0
 */
public enum AsyncFunctionFlagEnum implements EnumAware{

	PAY("pay", "支付流程"),
	REFUND("refund", "退款流程"),
	PAYACCT("payAcct","支付记账流程"),
	REFUNDACCT("refundAcct","退款下账流程"),
	;

	private String code;
	private String msg;

	private static Map<String, AsyncFunctionFlagEnum> map;

	AsyncFunctionFlagEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, AsyncFunctionFlagEnum gateChnType) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, gateChnType);
	}

	public static AsyncFunctionFlagEnum get(String code) {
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
}
