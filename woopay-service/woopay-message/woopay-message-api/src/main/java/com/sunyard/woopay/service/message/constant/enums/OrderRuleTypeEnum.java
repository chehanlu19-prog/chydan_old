package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 排序规则枚举
 * @date 2022-01-16 10:09:29
 * @Version 1.0
 */
public enum OrderRuleTypeEnum implements EnumAware {
	KEY_VALUE("0", "根据:key1=value1&key2=value2...进行报文排序"),
	VALUE_VALUE("1","根据:key1value1key2value2...进行报文排序"),
	;

	private String code;
	private String msg;

	private static Map<String, OrderRuleTypeEnum> map;

	OrderRuleTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, OrderRuleTypeEnum orderRuleTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, orderRuleTypeEnum);
	}

	public static OrderRuleTypeEnum get(String code) {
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
