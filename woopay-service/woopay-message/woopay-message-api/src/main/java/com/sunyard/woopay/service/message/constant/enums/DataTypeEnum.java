package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 数据类型枚举
 * @date 2022-01-16 10:01:47
 * @Version 1.0
 */
public enum DataTypeEnum implements EnumAware {

	JSON("0", "JSON类型"),
	STRING("1","String类型"),
	;

	private String code;
	private String msg;

	private static Map<String, DataTypeEnum> map;

	DataTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, DataTypeEnum dataTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, dataTypeEnum);
	}

	public static DataTypeEnum get(String code) {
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
