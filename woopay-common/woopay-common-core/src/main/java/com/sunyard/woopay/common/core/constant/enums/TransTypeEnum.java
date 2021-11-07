package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 交易类型类型枚举
 * @date 2021-07-22 14:32:16
 * @Version 1.0
 */
public enum TransTypeEnum implements EnumAware{
	GeneralPay("GeneralPay", "普通支付订单创建"),
	GeneralWake("GeneralWake", "普通支付订单订单唤醒"),
	MergePay("MergePay", "合单支付订单创建"),
	MergeWake("MergeWake", "合单支付订单唤醒"),
	Withdrawal("Withdrawal","二级商户提现"),

	;

	private String code;
	private String msg;

	private static Map<String, TransTypeEnum> map;

	TransTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, TransTypeEnum transTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, transTypeEnum);
	}

	public static TransTypeEnum get(String code) {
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
