package com.sunyard.woopay.common.core.constant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CalcStatusEnum {

	ONLINE("00", "跳转支付"),
	SCAN("01", "客户被扫支付"),
	DYNAMIC_CODE("02", "客户主扫动态码"),
	STATIC_CODE("03", "客户主扫静态码"),
	MANUAL_REPAY("04", "手动还款"),
	AUTO_REPAY("05", "自动还款");

	private String code;

	private String name;
	}
