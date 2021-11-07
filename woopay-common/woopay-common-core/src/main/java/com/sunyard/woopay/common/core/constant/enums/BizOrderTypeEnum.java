package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author daoq.c
 * @program: woopay
 * @description: 账单订单类型枚举
 * @date 2021-04-14 09:33:04
 * @Version 1.0
 */
public enum BizOrderTypeEnum implements EnumAware{

	SUCCESS("01", "支付"),
	REFUND("02", "退款"),
	REVOKED("03", "撤销"),
	;

	private String code;
	private String msg;

	private static Map<String, BizOrderTypeEnum> map;

	BizOrderTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, BizOrderTypeEnum bizType) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, bizType);
	}

	public static BizOrderTypeEnum get(String code) {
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
