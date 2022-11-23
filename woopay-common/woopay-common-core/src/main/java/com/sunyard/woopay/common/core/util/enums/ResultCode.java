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
	DATEBASE_ERROR("SYS_ERROR_DB","数据库异常"),


	/**
	 * 缺少必选参数
	 */
	MISS_PARAM("MISS_PARAM", "参数校验失败"),

	/**
	 * 非法的参数
	 */
	ILLEGAL_PARAM("ILLEGAL_PARAM", "非法的参数"),
	/**
	 * 业务处理失败
	 */
	DEAL_BIZ_ERROR("DEAL_BIZ_ERROR", "业务处理失败"),
	AUTH_NOT_ENOUGH("AUTH_NOT_ENOUGH", "权限不足");

	;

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
