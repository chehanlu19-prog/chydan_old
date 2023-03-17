package com.sunyard.woopay.exchange.enums;


import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum OrderSourceEnums implements EnumAware {

	ORDER_CHYDAN_APP("ORDER_CHYDAN_APP","04","chydan应用app"),
	ORDER_MER_APP("ORDER_MER_APP","00","商户app"),
	ORDER_MER_MINI_APP("ORDER_MER_MINI_APP","01","商户小程序"),
	ORDER_WECHAT_APP("ORDER_WECHAT_APP","03","微信小程序"),
	ORDER_MER_SYSTEM("ORDER_MER_SYSTEM","02","商户收银系统"),
	CHYDAN_MALL("CHYDAN_MALL","","chydan商城"),
	;

	private String code;
	private String oldCode;
	private String msg;

	private OrderSourceEnums(String code, String oldCode, String msg) {
		this.code = code;
		this.oldCode = oldCode;
		this.msg = msg;
	}

	/**
	 * 翻译: 如果从原来的枚举中能获取到值，则翻译成新的枚举，如果不是，则说明是新的枚举值。
	 *
	 * @param str
	 * @return
	 */
	public static String transCodeByStr(String str) {
		OrderSourceEnums[] items = OrderSourceEnums.values();
		for (OrderSourceEnums var : items) {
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
