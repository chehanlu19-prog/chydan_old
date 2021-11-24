package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 签名类型枚举
 * @date 2021-04-14 09:33:04
 * @Version 1.0
 */
public enum SignTypeEnum implements EnumAware{

	RSA("RSA", "RSA"),
	RSA2("token", "token"),
	MD5("MD5", "MD5"),
	;

	private String code;
	private String msg;

	private static Map<String, SignTypeEnum> map;

	SignTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, SignTypeEnum signTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, signTypeEnum);
	}

	public static SignTypeEnum get(String code) {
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
