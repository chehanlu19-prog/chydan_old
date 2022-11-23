package com.sunyard.woopay.exchange.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description 合同结果枚举值
 * @Author taoye
 * @Date 2020/4/1 2:38
 * @Version 1.0
 */
public enum QueryResEnum implements EnumAware {


	S("S", "处理成功"),
	NO_RES("NO_RES","查询无结果"),
	OD_CONTRACT_NOT_FOUND("OD_CONTRACT_NOT_FOUND","四次付协议未生成，请稍后再查"),
	;

	private String code;
	private String msg;

	QueryResEnum(String code, String msg) {
		this.code = code;
		this.msg = msg;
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

