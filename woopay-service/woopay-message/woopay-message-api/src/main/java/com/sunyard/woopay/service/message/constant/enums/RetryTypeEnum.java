package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 重试类型枚举
 * @date 2022-01-16 10:06:13
 * @Version 1.0
 */
public enum RetryTypeEnum implements EnumAware {

	NO_RETRY("N", "不重试"),
	FIX_INTERVAL_RETRY("A","固定间隔重试"),
	SPECIFIED_INTEERVAL_RETRY("B","指定间隔重试"),
	USE_FORMULA_INTEERVAL_RETRY("C", "根据间隔公式重试"),
	;

	private String code;
	private String msg;

	private static Map<String, RetryTypeEnum> map;

	RetryTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, RetryTypeEnum retryTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, retryTypeEnum);
	}

	public static RetryTypeEnum get(String code) {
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

	public void setCode(String code) {
		this.code = code;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}
