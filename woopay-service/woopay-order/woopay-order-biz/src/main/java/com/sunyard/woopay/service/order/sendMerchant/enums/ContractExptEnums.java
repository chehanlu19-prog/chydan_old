package com.sunyard.woopay.service.order.sendMerchant.enums;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/3/29 20:31
 */
public enum ContractExptEnums implements EnumAware {

	EXPT_DEAL("01", "处理中"),
	EXPT_DONE("02", "已解决"),
	EXPT_FAIL("03", "未解决"),
	;

	private String code;
	private String msg;

	ContractExptEnums(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	@Override
	public String getCode() {
		return null;
	}

	@Override
	public String getMsg() {
		return null;
	}
}
