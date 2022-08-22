package com.sunyard.woopay.service.core.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum CoreBizError implements EnumAware {
	AUTH_FAIL("AUTH_FAIL", "实名认证失败"),
	FACE_AUTH_FAIL("FACE_AUTH_FAIL","人脸识别失败"),
	NO_ORGAN_BIZ_CONF("NO_ORGAN_BIZ_CONF","机构业务配置信息不存在"),
	NO_CORE_ACQ_RULE("NO_CORE_ACQ_RULE", "收单路由信息不存在"),
	NO_CORE_ORGAN_INFO("NO_CORE_ORGAN_INFO","机构信息不存在"),
	NO_PAY_METH_INFO("NO_PAY_METH_INFO","支付信息配置不存在"),
	NO_ID_INFO("NO_ID_INFO", "客户身份信息不存在"),
	;

	private String code;

	private String msg;

	CoreBizError(String code, String msg) {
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
