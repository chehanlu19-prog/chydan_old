package com.sunyard.woopay.service.calc.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum CalcFeeError implements EnumAware {
	NO_CALC_RULE("NO_CALC_RULE", "计费规则不存在"),
	MISSING_BLNG_SRC_ID("MISSING_BLNG_SRC_ID", "所属源编号不能为空"),
	NO_CALC_TYPE("NO_CALC_TYPE", "计费类型不存在"),
	MISSING_TYPE("MISSING_TYPE", "计费类型不能为空"),
	MISSING_ORDER_PAY_AMT("MISSING_ORDER_PAY_AMT", "订单金额不能为空"),
	MISSING_PAY_METH_ID("MISSING_PAY_METH_ID", "计算通道或提现手续费时,支付方式编号不能为空"),
	MISSING_PAY_CHANNEL("MISSING_PAY_CHANNEL", "支付方式为微信时，支付产品类型不能为空"),
	MISSING_PAY_GALLERY_ID("MISSING_PAY_GALLERY_ID", "计算通道手续费时，通道编号不能为空"),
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
