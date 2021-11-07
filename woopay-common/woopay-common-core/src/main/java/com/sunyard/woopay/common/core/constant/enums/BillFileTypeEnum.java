package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 平台生成对账单类型枚举
 * @date 2021-05-13 14:30:07
 * @Version 1.0
 */
public enum BillFileTypeEnum implements EnumAware{

	CSV("01", "CSV"),
	EXCEL("02", "EXCEL"),
	;
	private String code;
	private String msg;

	private static Map<String, BillFileTypeEnum> map;

	BillFileTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, BillFileTypeEnum billTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, billTypeEnum);
	}

	public static BillFileTypeEnum get(String code) {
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
