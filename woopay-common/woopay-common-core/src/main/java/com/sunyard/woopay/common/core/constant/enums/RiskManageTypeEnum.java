package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 风控管理类型枚举
 * @date 2021-07-22 14:32:16
 * @Version 1.0
 */
public enum RiskManageTypeEnum implements EnumAware{
	BLACKLIST("blacklist", "黑名单"),

	;

	private String code;
	private String msg;

	private static Map<String, RiskManageTypeEnum> map;

	RiskManageTypeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, RiskManageTypeEnum riskManageTypeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, riskManageTypeEnum);
	}

	public static RiskManageTypeEnum get(String code) {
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
