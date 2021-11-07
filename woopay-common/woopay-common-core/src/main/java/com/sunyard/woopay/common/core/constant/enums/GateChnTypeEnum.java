package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 支付类型枚举
 * @date 2021-04-12 20:30:07
 * @Version 1.0
 */
public enum GateChnTypeEnum implements EnumAware{

	ALIPAY("ALIPAY", "支付宝支付"),
	WXPAY("WXPAY", "微信支付"),
	ZJB2B("ZJB2B", "中金B2B支付"),
	ZJB2C("ZJB2C", "中金B2C支付"),
	;

	private String code;
	private String msg;

	private static Map<String, GateChnTypeEnum> map;

	GateChnTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, GateChnTypeEnum gateChnType) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, gateChnType);
	}

	public static GateChnTypeEnum get(String code) {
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
