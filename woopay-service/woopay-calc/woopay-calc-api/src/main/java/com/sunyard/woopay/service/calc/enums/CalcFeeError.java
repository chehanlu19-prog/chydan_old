package com.sunyard.woopay.service.calc.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum CalcFeeError implements EnumAware {
	NO_CALC_RULE("NO_CALC_RULE", "计费规则不存在"),
	MISSING_BLNG_SRC_TYPE("MISSING_BLNG_SRC_TYPE", "所属源类型不能为空"),
	MISSING_BLNG_SRC_ID("MISSING_BLNG_SRC_ID", "所属源ID不能为空"),
	MISSING_BLNG_GALLERY_NO("MISSING_BLNG_GALLERY_NO", "所属通道编号不能为空"),
	MISSING_TYPE("MISSING_TYPE", "计费类型不能为空"),
	MISSING_ORDER_PAY_AMT("MISSING_ORDER_PAY_AMT", "订单金额不能为空"),
	;

	private String code;
	private String msg;

	CalcFeeError(String code, String msg) {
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
