package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author daoq.c
 * @program: woopay
 * @description: 对账单调账类型枚举
 * @date 2021-05-13 14:30:07
 * @Version 1.0
 */
public enum BillHandlerEnum implements EnumAware{

	INIT("00", "未处理"),
	SUCCESS("01", "已处理"),
	EXECUTE("02", "处理中"),
	NOT("09", "无需处理"),
	;
	private String code;
	private String msg;

	private static Map<String, BillHandlerEnum> map;

	BillHandlerEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, BillHandlerEnum billTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, billTypeEnum);
	}

	public static BillHandlerEnum get(String code) {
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
