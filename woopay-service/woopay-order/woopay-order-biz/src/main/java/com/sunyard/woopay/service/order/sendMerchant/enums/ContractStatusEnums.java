package com.sunyard.woopay.service.order.sendMerchant.enums;

/**
 * @Description 合同状态：01-签署中,02-已完成,03-签署失败
 * @Author lvzhen
 * @Date 2022/3/29 14:51
 * @Version 1.0
 */
public enum ContractStatusEnums implements EnumAware {

	CT_DOING("01", "签署中"),
	CT_DONE("02", "签署成功"),
	CT_FAIL("03","签署失败"),
	;
	private String code;
	private String msg;

	ContractStatusEnums(String code, String name) {
		this.code = code;
		this.msg = name;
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
