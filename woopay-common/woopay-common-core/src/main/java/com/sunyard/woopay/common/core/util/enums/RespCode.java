package com.sunyard.woopay.common.core.util.enums;


/**
 * @Description 服务调用状态码
 * @Author zhangxin
 * @Date 2018/6/26 14:15
 * @Version 1.0
 */
public enum RespCode {

	SUCCESS("10000", "接口调用成功"),
	WAIT_PAY("10003", "等待支付"),
	UNKNOWN_ERROR("20000", "服务不可用"),
	INSUFFICIENT_AUTH("20001", "授权权限不足"),
	MISS_REQUIRED_PARAM("40001", "缺少必选参数"),
	WRONG_PARAM("40002", "非法的参数"),
	FAIL("40004", "业务处理失败"),
	ENCRYPT_ERROR("50000", "加密异常"),
	EMENCRYPT_ERROR("50001", "解密异常"),
	SIGN_ERROR("50002", "加签异常"),
	EMSIGN_ERROR("50003", "解签异常"),
	UNKNOWN_EXCEPTION("90000", "未知异常");

	String code;
	String msg;

	RespCode(String code, String msg) {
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
		for (RespCode respCode : RespCode.values()) {
			if (code.equals(respCode.getCode())) {
				return respCode.getMsg();
			}
		}
		return null;
	}
}
