package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单类型枚举  01-日账单  02-月账单
 * @date 2022-03-22 10:30:07
 * @Version 1.0
 */
public enum FileTypeEnum implements EnumAware{

	DAY_BILL("01", "日账单"),
	MONTH_BILL("02", "月账单"),
	;
	private String code;
	private String msg;

	private static Map<String, FileTypeEnum> map;

	FileTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, FileTypeEnum billTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, billTypeEnum);
	}

	public static FileTypeEnum get(String code) {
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
