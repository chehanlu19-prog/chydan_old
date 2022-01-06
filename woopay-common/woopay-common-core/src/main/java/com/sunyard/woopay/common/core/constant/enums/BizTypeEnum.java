package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author li.xiang
 * @program: woopay
 * @description: 业务类型枚举
 * @date 2021-04-14 09:33:04
 * @Version 1.0
 */
public enum BizTypeEnum implements EnumAware{

	ALL("00", "全额"),
	STAGE("01", "分期"),
	REPAY("02", "还款");


	private String code;
	private String msg;

	private static Map<String, BizTypeEnum> map;

	BizTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, BizTypeEnum bizType) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, bizType);
	}

	public static BizTypeEnum get(String code) {
		return map.get(code);
	}

	public static Map<String, BizTypeEnum> getList() {
		return map;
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
