package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 终端类型枚举
 * @date 2021-04-12 20:30:07
 * @Version 1.0
 */
public enum TerminalTypeEnum implements EnumAware{

	PC("A", "PC-电脑"),
	MB("B", "手机"),
	IPAD("C","平板"),

	;


	private String code;
	private String msg;

	private static Map<String, TerminalTypeEnum> map;

	TerminalTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, TerminalTypeEnum terminalType) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, terminalType);
	}

	public static TerminalTypeEnum get(String code) {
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
