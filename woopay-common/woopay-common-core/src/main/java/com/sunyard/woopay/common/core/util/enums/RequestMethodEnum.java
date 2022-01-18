package com.sunyard.woopay.common.core.util.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 请求方式枚举
 * @date 2022-01-18 15:45:49
 * @Version 1.0
 */
public enum RequestMethodEnum  implements EnumAware {

	HTTP("HTTP", "HTTP请求"),
	GET("GET","GET请求"),
	;

	private String code;
	private String msg;

	private static Map<String, RequestMethodEnum> map;

	RequestMethodEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, RequestMethodEnum requestMethodEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, requestMethodEnum);
	}

	public static RequestMethodEnum get(String code) {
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
