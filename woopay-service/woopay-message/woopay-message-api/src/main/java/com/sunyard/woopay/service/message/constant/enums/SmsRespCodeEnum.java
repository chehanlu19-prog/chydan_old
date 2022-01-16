package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 短信平台响应结果参数描述
 * @date 2022-01-15 14:09:34
 * @Version 1.0
 */
public enum SmsRespCodeEnum {

	SUCCESS("200", "成功"),
	USER_ERROR("3000", "用户名或密码错误"),
	MOBEL_ERROR("3001", "手机号格式错误"),
	CONTENT_ERROR("3002", "短信内容为空或者短信内容超出500字符"),
	NO_SIGN_ERROR("3003", "无签名，必须，格式：【签名】签名字数必须为2-8个文字"),
	ACCT_STOPED_ERROR("3004", "该账户已被停用"),
	NO_SERVICE_ERROR("3006", "该账户没有此项服务"),
	NO_BALANCE_ERROR("3007", "余额不足，请先充值"),
	SIGN_ERROR("3008", "签名错误"),
	SYSTEM_ERROR("3009", "系统错误"),
	CHECK_SIGN_ERROR("3010", "签名审核未通过"),
	CODE_ERROR("3011", "拓展码错误"),

	;


	String code;
	String msg;

	SmsRespCodeEnum(String code, String msg) {
		this.code = code;
		this.msg = msg;
		put(code, this);
	}


	private static Map<String, SmsRespCodeEnum> map;

	public static void put(String code, SmsRespCodeEnum smsRespCodeEnum) {
		if (MapUtils.isEmpty(map)) {
			map = new HashMap<>();
		}
		map.put(code, smsRespCodeEnum);
	}

	public static SmsRespCodeEnum get(String code) {
		return map.get(code);
	}




	public String code() {
		return code;
	}

	public String msg() {
		return msg;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

}
