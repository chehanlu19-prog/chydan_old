package com.sunyard.woopay.service.core.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

public enum CoreBizError implements EnumAware {
	AUTH_FAIL("AUTH_FAIL", "实名认证失败"),
	FACE_AUTH_FAIL("FACE_AUTH_FAIL","人脸识别失败")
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
