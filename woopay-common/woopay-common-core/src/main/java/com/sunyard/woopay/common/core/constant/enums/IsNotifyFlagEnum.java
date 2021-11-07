package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 是否通知标志枚举
 * @date 2021-04-14 09:33:04
 * @Version 1.0
 */
public enum IsNotifyFlagEnum implements EnumAware{

	YES("Y", "已发送通知"),
	NO("N", "未通知"),
	;

	private String code;
	private String msg;

	private static Map<String, IsNotifyFlagEnum> map;

	IsNotifyFlagEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, IsNotifyFlagEnum isNotifyFlagEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, isNotifyFlagEnum);
	}

	public static IsNotifyFlagEnum get(String code) {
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
