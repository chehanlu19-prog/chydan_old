package com.sunyard.woopay.exchange.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @author hanlu.che
 * @date 2022/8/16 14:35
 */
public enum ProductCodeEnum implements EnumAware {
	ONLINE("ONLINE", "00", "线上支付"),
	STATIC_CODE("STATIC_CODE", "03", "客户主扫静态码"),
	DYNAMIC_CODE("DYNAMIC_CODE", "02", "客户主扫动态码"),
	SCAN("SCAN", "01", "客户被扫"),

	;

	private String code;
	private String oldCode;
	private String msg;

	private ProductCodeEnum(String code, String oldCode, String msg) {
		this.code = code;
		this.oldCode = oldCode;
		this.msg = msg;
	}

	/**
	 * 翻译: 如果从原来的枚举中能获取到值，则翻译成新的枚举，如果不是，则说明是新的枚举值。
	 * 00-线上支付
	 * 01-客户被扫支付
	 * 02-客户主扫-动态码
	 * 03-客户主扫-静态码
	 *
	 * @param str
	 * @return
	 */
	public static String transCodeByStr(String str) {
		ProductCodeEnum[] items = ProductCodeEnum.values();
		for (ProductCodeEnum var : items) {
			if (var.getOldCode().equals(str)) {
				return var.getCode();
			}
		}
		return str;
	}

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return msg;
	}

	public String getOldCode() {
		return oldCode;
	}
}
