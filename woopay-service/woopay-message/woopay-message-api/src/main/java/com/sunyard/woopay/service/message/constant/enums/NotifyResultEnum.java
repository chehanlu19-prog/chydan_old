package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 通知结果枚举
 * @date 2022-01-16 10:04:16
 * @Version 1.0
 */
public enum NotifyResultEnum implements EnumAware {

	NOTIFY_ING("I", "通知中"),
	NOTIFY_SUCCESS("S","通知成功"),
	NOTIFY_FAIL("F","通知失败"),
    ;
	private String code;
	private String msg;

	private static Map<String, NotifyResultEnum> map;

	NotifyResultEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, NotifyResultEnum notifyResultEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, notifyResultEnum);
	}

	public static NotifyResultEnum get(String code) {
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
