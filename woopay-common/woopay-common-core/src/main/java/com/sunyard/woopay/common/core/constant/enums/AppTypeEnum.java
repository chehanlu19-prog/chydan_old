package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 应用类型枚举
 * @date 2021-04-14 09:33:04
 * @Version 1.0
 */
public enum AppTypeEnum implements EnumAware{

	APP("01", "APP"),
	JSAPI("02", "公众号"),
	MINI("03", "小程序"),
	LIFE("04", "生活号"),
	WEB("05", "电脑网页"),
	H5("06", "手机网页"),
	;

	private String code;
	private String msg;

	private static Map<String, AppTypeEnum> map;

	AppTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, AppTypeEnum gateChnType) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, gateChnType);
	}

	public static AppTypeEnum get(String code) {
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
