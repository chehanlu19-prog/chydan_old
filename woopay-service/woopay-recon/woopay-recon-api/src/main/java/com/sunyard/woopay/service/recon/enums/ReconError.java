package com.sunyard.woopay.service.recon.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum ReconError implements EnumAware {

	RECON_ORDER_NOT_SUPPORT("R10010001", "不支持该类型交易订单对账"),

	;
	private String code;
	private String msg;

	ReconError(String code, String name) {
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
