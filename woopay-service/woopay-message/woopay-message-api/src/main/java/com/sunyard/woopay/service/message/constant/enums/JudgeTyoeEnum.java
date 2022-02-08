package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 判定返回结果成功方式枚举
 * @date 2022-01-16 10:02:33
 * @Version 1.0
 */
public enum JudgeTyoeEnum implements EnumAware {

	STATUS_CODE("0", "根据通讯返回状态判断交易结果"),
	RETURN_CODE("1","根据返回值判断交易结果"),
	;

	private String code;
	private String msg;

	private static Map<String, JudgeTyoeEnum> map;

	JudgeTyoeEnum(String code, String name) {
		this.code = code;
		this.msg = name;
		put(code, this);
	}

	public static void put(String code, JudgeTyoeEnum judgeTyoeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, judgeTyoeEnum);
	}

	public static JudgeTyoeEnum get(String code) {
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
