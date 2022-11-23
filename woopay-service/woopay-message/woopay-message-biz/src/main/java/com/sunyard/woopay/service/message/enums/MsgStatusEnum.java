package com.sunyard.woopay.service.message.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;

/**
 * @author taoye
 * @version 1.0
 * @desc 短信相关的枚举
 * @date 2022/7/14 15:35
 */
public enum MsgStatusEnum implements EnumAware {
	//短信平台发送成功
	DELIVRD("DELIVRD","发送成功"),; //DELIVRD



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

	MsgStatusEnum(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}
}
