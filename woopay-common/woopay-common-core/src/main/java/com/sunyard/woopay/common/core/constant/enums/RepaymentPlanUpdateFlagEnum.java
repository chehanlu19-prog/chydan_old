package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 调信贷更新还款计划结果标志
 * @date 2022-01-19 15:47:51
 * @Version 1.0
 */
public enum RepaymentPlanUpdateFlagEnum implements EnumAware{

	INIT("I", "初始状态"),
	SUCCESS("S", "信贷还款计划更新成功"),
	FAIL("F", "信贷还款计划更新失败");

	private String code;
	private String msg;

	private static Map<String, RepaymentPlanUpdateFlagEnum> map;

	RepaymentPlanUpdateFlagEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, RepaymentPlanUpdateFlagEnum repaymentPlanUpdateFlagEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, repaymentPlanUpdateFlagEnum);
	}

	public static RepaymentPlanUpdateFlagEnum get(String code) {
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

	public static Map<String, RepaymentPlanUpdateFlagEnum> getList() {
		return map;
	}
}
