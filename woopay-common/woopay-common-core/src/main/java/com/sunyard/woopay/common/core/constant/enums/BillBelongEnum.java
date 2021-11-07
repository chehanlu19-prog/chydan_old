package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author daoq.c
 * @program: woopay
 * @description: 对账单归属类型枚举
 * @date 2021-05-13 14:30:07
 * @Version 1.0
 */
public enum BillBelongEnum implements EnumAware{

	PLAT("A", "平台"),
	OUT("B", "外部"),
	;
	private String code;
	private String msg;

	private static Map<String, BillBelongEnum> map;

	BillBelongEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, BillBelongEnum billTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, billTypeEnum);
	}

	public static BillBelongEnum get(String code) {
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
