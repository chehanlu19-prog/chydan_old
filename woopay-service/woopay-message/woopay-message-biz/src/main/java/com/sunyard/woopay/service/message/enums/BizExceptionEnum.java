package com.sunyard.woopay.service.message.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @author wd
 * @program: woopay
 * @description: 消息中心异常消息枚举
 * @date 2022-01-14 14:18:38
 * @Version 1.0
 */
public enum BizExceptionEnum implements EnumAware {

	MESSAGEEVENT_NO_ERROR("no_messageEvent","消息事件未配置"),
	ATTACH_NOT_EXIST("ATTACH_NOT_EXIST","附件不存在"),

	;


	private String code;
	private String msg;

	BizExceptionEnum(String code, String name) {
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
