package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author woopay
 * @date 2018/9/30 对账单格式
 */
public enum BillFormatEnum implements EnumAware{

	VARIABLE("01", "变长报文"),
	FIXED("02", "定长报文"),
	XML("03", "xml报文"),
	;

	private String code;
	private String msg;

	private static Map<String, BillFormatEnum> map;

	BillFormatEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, BillFormatEnum bizType) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, bizType);
	}

	public static BillFormatEnum get(String code) {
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
