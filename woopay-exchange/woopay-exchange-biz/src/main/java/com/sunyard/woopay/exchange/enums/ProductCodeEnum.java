package com.sunyard.woopay.exchange.enums;

import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @author hanlu.che
 * @date 2022/8/16 14:35
 */
public enum ProductCodeEnum implements EnumAware {
	ONLINE("ONLINE", "线上支付"),
	STATIC_CODE("STATIC_CODE", "客户主扫静态码"),
	DYNAMIC_CODE("DYNAMIC_CODE", "客户主扫动态码"),
	SCAN("SCAN", "客户被扫"),

	;

	private String code;
	private String msg;

	private ProductCodeEnum(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public static String getCodeByStr(String str) {
//		00-线上支付
//		01-客户被扫支付
//		02-客户主扫-动态码
//		03-客户主扫-静态码
		if (StringUtils.isNotEmpty(str)) {
			switch (str) {
				case "00":
					return ProductCodeEnum.ONLINE.getCode();
				case "01":
					return ProductCodeEnum.SCAN.getCode();
				case "02":
					return ProductCodeEnum.DYNAMIC_CODE.getCode();
				case "03":
					return ProductCodeEnum.STATIC_CODE.getCode();
			}
		}
		return null;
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
