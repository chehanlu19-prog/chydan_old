package com.sunyard.woopay.service.core.sendFunder.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum PaymentError implements EnumAware {

	LACK_SIGN_TRANS_CODE("LACK_SIGN_TRANS_CODE", "必须输入交易码(transCode)"),
	LACK_SIGN_TYPE("LACK_SIGN_TYPE", "必须输入签名类型(signType)"),
	LACK_SOURCE_TYPE("LACK_SOURCE_TYPE", "必须配置源类型(sourceType)"),
	LACK_REQ_DATE("LACK_REQ_DATE", "必须输入请求日期(reqDate)"),
	LACK_REQ_TIME("LACK_REQ_TIME", "必须输入请求时间(reqTime)"),
	LACK_VERSION("LACK_VERSION", "必须配置服务版本号(version)"),
	LACK_BIZ_CONTENT("LACK_BIZ_CONTENT", "必须输入业务参数(bizContent)"),
	LACK_SIGN("LACK_SIGN", "必须输入签名(sign)"),
	LACK_SERVICE_ADDRESS("LACK_SERVICE_ADDRESS", "必须配置服务地址(serviceAddress)"),
	ILLEGAL_REQ_DATE("ILLEGAL_REQ_DATE", "非法的请求日期(yyyyMMdd)"),
	ILLEGAL_REQ_TIME("ILLEGAL_REQ_TIME", "非法的请求时间(HHmmss)"),
	ILLEGAL_SIGN_TYPE("ILLEGAL_SIGN_TYPE", "非法的签名类型(signType)"),
	ILLEGAL_VERSION("ILLEGAL_VERSION", "非法的服务版本(version)"),
	ILLEGAL_SOURCE_TYPE("ILLEGAL_SOURCE_TYPE", "非法的源类型(sourceType)"),
	AUTH_SIGN("AUTH_SIGN", "签名验证未通过"),
	AUTH_CORP_SECRET("AUTH_CORP_SECRET", "企业尚未申请密钥"),
	ABNORMAL_TRADING("ABNORMAL_TRADING", "异常交易,交易结果未知"),
	;
	private String code;
	private String msg;

	PaymentError(String code, String name) {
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
