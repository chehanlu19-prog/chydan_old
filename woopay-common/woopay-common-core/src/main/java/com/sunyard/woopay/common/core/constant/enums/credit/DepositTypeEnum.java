package com.sunyard.woopay.common.core.constant.enums.credit;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 平台保证金变动类型：
 */
public enum DepositTypeEnum implements EnumAware {

	BORROW("00", "借款申请"),
	BORROW_CANCEL("01", "借款申请取消"),
	REPAY("02", "还款"),
	REFUND("03", "退款"),

	;

	private static Map<String, DepositTypeEnum> map;
	private String code;
	private String msg;

	DepositTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, DepositTypeEnum acctDrctnEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, acctDrctnEnum);
	}

	public static DepositTypeEnum get(String code) {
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
