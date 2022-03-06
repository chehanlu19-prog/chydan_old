package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 通知类型枚举
 * @date 2022-03-01 10:01:47
 * @Version 1.0
 */
public enum EventTypeEnum implements EnumAware {

	COMMON("1", "常规通知"),
	ABNORMAL("2","异常通知"),
	;

	private String code;
	private String msg;

	private static Map<String, EventTypeEnum> map;

	EventTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, EventTypeEnum eventTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, eventTypeEnum);
	}

	public static EventTypeEnum get(String code) {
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
