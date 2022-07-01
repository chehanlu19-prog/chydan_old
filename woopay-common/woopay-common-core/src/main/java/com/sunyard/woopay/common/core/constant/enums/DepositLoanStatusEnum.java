package com.sunyard.woopay.common.core.constant.enums;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金放款状态
 * @date 2022/5/30 19:54
 */
public enum DepositLoanStatusEnum  implements EnumAware{
	LOAN_IS_DENY("02","已经撤销放款抵扣"),
	LOAN_DENY_NOTIFY("01","通知撤销放款"),
	LOAN_SUCCESS("00","放款成功");

	private String code;
	private String msg;

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return msg;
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
