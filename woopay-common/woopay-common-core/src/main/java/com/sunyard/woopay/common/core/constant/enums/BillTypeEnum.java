package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单类型枚举
 * @date 2021-05-13 14:30:07
 * @Version 1.0
 */
public enum BillTypeEnum implements EnumAware{

	ALIPAY("ALIPAY", "支付宝支付对账单"),
	WXPAY("WXPAY", "微信支付对账单"),
	ZJB2B("ZJB2B", "中金B2B对账单"),
	ZJB2C("ZJB2C", "中金B2C对账单"),
	ACCT("UNIONACCT","账户系统对账单"),
	;
	private String code;
	private String msg;

	private static Map<String, BillTypeEnum> map;

	BillTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, BillTypeEnum billTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, billTypeEnum);
	}

	public static BillTypeEnum get(String code) {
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
