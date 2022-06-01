package com.sunyard.woopay.common.core.constant.enums.credit;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 操作类型
 */
public enum PlatDepositEnum implements EnumAware {

	BORROW("00", "借款申请"),
	BORROW_CANCEL("01", "借款申请取消"),
	REPAY("02", "还款"),
	REFUND("03", "退款"),

	FROZEN("1", "冻结"),
	OVERTIME("2", "逾期抵扣"),
	PURCHASE("3", "收买撤销抵扣"),
	UNFREEZE("4", "解冻"),
	RECHARGE("5", "充值"),
	BUY_AND_UNFREEZE("6", "收买撤销解冻"),


	;

	private static Map<String, PlatDepositEnum> map;
	private String code;
	private String msg;


	PlatDepositEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, PlatDepositEnum platDepositEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, platDepositEnum);
	}

	public static PlatDepositEnum get(String code) {
		return map.get(code);
	}


	public static String caleEnum(String code) {
		PlatDepositEnum var = PlatDepositEnum.get(code);

		switch (var) {
			case BORROW:
				return PlatDepositEnum.FROZEN.getCode();
			case BORROW_CANCEL:
			case REPAY:
			case REFUND:
				return PlatDepositEnum.UNFREEZE.getCode();
			default:
				return var.getCode();
		}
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
