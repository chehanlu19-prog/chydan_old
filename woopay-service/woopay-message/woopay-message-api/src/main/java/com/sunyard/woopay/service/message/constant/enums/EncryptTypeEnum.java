package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 加密类型枚举
 * @date 2022-01-16 10:00:32
 * @Version 1.0
 */
public enum EncryptTypeEnum implements EnumAware {

	NO_ENC("0", "无需加解密"),
	BASE64("1","BASE64加密"),
	AES("2","AES加密"),
	RSA("3", "RSA加密"),
	;

	private String code;
	private String msg;

	private static Map<String, EncryptTypeEnum> map;

	EncryptTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, EncryptTypeEnum encryptTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, encryptTypeEnum);
	}

	public static EncryptTypeEnum get(String code) {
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
