package com.sunyard.woopay.common.core.util.enums;

/**
 * @author taoye
 * @version 1.0
 * @desc 对管理端返回的code,msg
 * @date 2022/5/11 14:44
 */
public enum ResultCode {
	SUCCESS("SUCCESS", "返回成功"),
	FAIL("FAIL", "返回失败"),
	UNKNOWN_EXCEPTION("UNKNOWN_EXCEPTION", "未知异常"),
	UNKNOWN_ERROR("UNKNOWN_ERROR", "系统异常"),
	DATEBASE_ERROR("DATEBASE_ERROR","数据库异常");

	private String code;
	private String msg;

	ResultCode(String code, String msg) {
		this.code = code;
		this.msg = msg;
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
