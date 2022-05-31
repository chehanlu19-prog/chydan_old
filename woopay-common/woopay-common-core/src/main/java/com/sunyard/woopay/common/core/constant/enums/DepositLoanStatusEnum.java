package com.sunyard.woopay.common.core.constant.enums;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/5/30 19:54
 */
public enum DepositLoanStatusEnum  implements EnumAware{
	LOAN_DENY("01","撤销放款"),
	LOAN_SUCCESS("00","放款成功");

	private String code;
	private String msg;

	@Override
	public String getCode() {
		return null;
	}

	@Override
	public String getMsg() {
		return null;
	}

	DepositLoanStatusEnum(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}
