package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 用户类型枚举
 * @date 2022-03-01 10:01:47
 * @Version 1.0
 */
public enum UserTypeEnum implements EnumAware {

	SENDER("1", "收件人"),
	CC("2","抄送人"),
	;

	private String code;
	private String msg;

	private static Map<String, UserTypeEnum> map;

	UserTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, UserTypeEnum userTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, userTypeEnum);
	}

	public static UserTypeEnum get(String code) {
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
