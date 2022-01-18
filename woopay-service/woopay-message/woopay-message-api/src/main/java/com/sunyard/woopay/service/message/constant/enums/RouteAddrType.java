package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 路由地址类型枚举
 * @date 2022-01-16 10:08:18
 * @Version 1.0
 */
public enum RouteAddrType implements EnumAware {

	STATIC("S", "静态地址"),
	DYNAMIC("D","动态地址"),
	;

	private String code;
	private String msg;

	private static Map<String, RouteAddrType> map;

	RouteAddrType(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, RouteAddrType routeAddrType) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, routeAddrType);
	}

	public static RouteAddrType get(String code) {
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
