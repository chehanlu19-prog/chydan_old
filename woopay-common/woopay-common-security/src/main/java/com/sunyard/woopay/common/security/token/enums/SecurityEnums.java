package com.sunyard.woopay.common.security.token.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/28 16:20
 * @Version : 1.0
 */
public enum SecurityEnums implements EnumAware {

	TOKEN_VERIFY_ERROR_001("TOKEN_VERIFY_ERROR_001", "登录状态异常,请重新登录"),
	TOKEN_VERIFY_ERROR_002("TOKEN_VERIFY_ERROR_002", "用户登录超时,请重新登录"),
	TOKEN_VERIFY_ERROR_003("TOKEN_VERIFY_ERROR_003", "系统异常,请稍后再试"),
	TOKEN_VERIFY_ERROR_004("TOKEN_VERIFY_ERROR_004", "系统异常,请稍后再试"),
	TOKEN_CREATE_ERROR_001("TOKEN_CREATE_ERROR_001", "系统异常,请稍后再试"),
	TOKEN_NULL_ERROR_001("TOKEN_NULL_ERROR_001", "非法的请求"),
	REQORDID_NULL_ERROR_001("REQORDID_NULL_ERROR_001", "非同一笔订单"),
	TOKEN_LACK_USER_ID("TOKEN_LACK_USER_ID", "必须传入用户编号"),
	TOKEN_LACK_SYSTEM_ID("TOKEN_LACK_SYSTEM_ID", "必须传入系统编号"),
	TOKEN_USER_ERROR_001("TOKEN_USER_ERROR_001", "用户登录失效,请重新登录"),
	TOKEN_DEVICE_ERROR_001("TOKEN_DEVICE_ERROR_001", "用户已在其他设备登录"),
	TOKEN_DEVICE_ERROR_002("TOKEN_DEVICE_ERROR_002", "用户已在其他地址登录"),
	UNAUTHORIZED_ACCESS_ERROR_001("UNAUTHORIZED_ACCESS_ERROR_001", "未授权访问"),
	TOKEN_SEARCH_ERROR_001("TOKEN_SEARCH_ERROR_001", "查询失败，请求数据不能为空"),
	TOKEN_DIFFERENT_SYSTEM_ID("TOKEN_DIFFERENT_SYSTEM_ID", "非法的系统编号"),
	TOKEN_DIFFERENT_USER_ID("TOKEN_DIFFERENT_USER_ID", "非法的用户编号"),
	ACCESS_USER_NOT_EXIST("ACCESS_USER_NOT_EXIST", "用户不存在"),
	ACCESS_USER_STATUS_ABNORMAL("ACCESS_USER_STATUS_ABNORMAL", "用户状态异常"),
	ACCESS_USER_LOCKED("ACCESS_USER_LOCKED", "用户已被锁定，请稍后再试"),
	FUN_USER_ERROR_001("FUN_USER_ERROR_001", "用户编号不能为空"),
	FUN_USER_ERROR_002("FUN_USER_ERROR_002", "功能编号不能为空"),
	FUN_USER_ERROR_003("FUN_USER_ERROR_003", "操作时间不能为空"),
	FUN_USER_ERROR_004("FUN_USER_ERROR_004", "连续操作次数超限"),
	OVER_002("OVER_002", "占位"),
	;

	private String code;
	private String msg;

	SecurityEnums(String code, String name) {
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
