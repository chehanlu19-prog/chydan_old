package com.sunyard.woopay.service.order.sendMerchant.enums;

/**
 * 上上签接口错误码
 *
 * @Author: lvzhen
 * @Date: 2022/3/29 14:51
 */
public enum BestSignCodeEnums implements EnumAware {


	BEST_SIGN_CODE_0("0", "成功"),
	BEST_SIGN_CODE_240011("240011", "过期"),
	;

	private String code;
	private String msg;

	BestSignCodeEnums(String code, String msg) {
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
