package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 业务类型枚举
 * @date 2021-04-14 09:33:04
 * @Version 1.0
 */
public enum OrderTypeEnum implements EnumAware{

	MERGE("A", "合单支付"),
	GENERAL("B", "普通支付"),

	;

	private String code;
	private String msg;

	private static Map<String, OrderTypeEnum> map;

	OrderTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, OrderTypeEnum orderType) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, orderType);
	}

	public static OrderTypeEnum get(String code) {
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
