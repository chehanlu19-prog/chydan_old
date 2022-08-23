package com.sunyard.woopay.exchange.enums;


import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum OrderSourceEnums implements EnumAware {

	ORDER_CHYDAN_APP("ORDER_CHYDAN_APP", "chydan应用app"),
	ORDER_MER_APP("ORDER_MER_APP", "商户app"),

	ORDER_WECHAT_APP("ORDER_WECHAT_APP", "微信小程序"),
	ORDER_MER_SYSTEM("ORDER_MER_SYSTEM", "商户收银系统"),
	;

	private String code;
	private String msg;

	private OrderSourceEnums(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	/**
	 * 翻译
	 *
	 * @param str
	 * @return
	 */
	public static String getCodeByStr(String str) {
		//00-商户APP
		//01-商户小程序
		//02-商户收银系统
		//03-平台小程序
		if (StringUtils.isNotEmpty(str)) {
			switch (str) {
				case "00":
					return OrderSourceEnums.ORDER_MER_APP.getCode();
				case "01":
					return OrderSourceEnums.ORDER_WECHAT_APP.getCode();
				case "02":
					return OrderSourceEnums.ORDER_MER_SYSTEM.getCode();
				case "03":
					return OrderSourceEnums.ORDER_CHYDAN_APP.getCode();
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
