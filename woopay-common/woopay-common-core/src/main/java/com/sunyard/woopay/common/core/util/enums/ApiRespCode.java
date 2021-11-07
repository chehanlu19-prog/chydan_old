package com.sunyard.woopay.common.core.util.enums;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/21 17:05
 * @Version : 1.0
 */
public enum ApiRespCode {

	/**
	 * 接口调用成功
	 */
	SUCCESS("10000", "接口调用成功"),

	/**
	 * 服务不可用
	 */
	FAIL("20000", "服务不可用"),

	/**
	 * 授权权限不足
	 */
	NO_AUTH("20001", "授权权限不足"),

	/**
	 * 缺少必选参数
	 */
	MISS_PARAM("40001", "参数校验失败"),

	/**
	 * 非法的参数
	 */
	ILLEGAL_PARAM("40002", "非法的参数"),
	/**
	 * 业务处理失败
	 */
	DEAL_BIZ_ERROR("40004", "业务处理失败"),
	/**
	 * 权限不足
	 */
	AUTH_NOT_ENOUGH("40006", "权限不足");

	String code;
	String msg;

	ApiRespCode(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public String value() {
		return code;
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

	/**
	 * 根据code获取value
	 *
	 * @param code
	 * @return java.lang.String
	 * @author caodaoqiang
	 * @date 2019/6/4 18:20
	 */
	public static String getValueByCode(String code) {
		for (ApiRespCode respCode : ApiRespCode.values()) {
			if (code.equals(respCode.getCode())) {
				return respCode.getMsg();
			}
		}
		return null;
	}
}
