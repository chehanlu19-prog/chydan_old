package com.sunyard.woopay.common.core.util.enums;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum ApiError implements EnumAware {

	LACK_SIGN_TRANS_CODE("LACK_SIGN_TRANS_CODE", "必须输入交易码(transCode)"),
	LACK_SIGN_TYPE("LACK_SIGN_TYPE", "必须输入签名类型(signType)"),
	LACK_REQ_DATE("LACK_REQ_DATE", "必须输入请求日期(reqDate)"),
	LACK_REQ_TIME("LACK_REQ_TIME", "必须输入请求时间(reqTime)"),
	LACK_VERSION("LACK_VERSION", "必须输入服务版本号(version)"),
	LACK_BIZ_CONTENT("LACK_BIZ_CONTENT", "必须输入业务参数(bizContent)"),
	LACK_SIGN("LACK_SIGN", "必须输入签名(sign)"),
	SOURCE_TYPE("SOURCE_TYPE", "必须输入请求源类型(sourceType)"),
	ILLEGAL_BIZ_SYS_ID("ILLEGAL_BIZ_SYS_ID","非法的系统编号(bizSysId)"),
	ILLEGAL_REQ_DATE("ILLEGAL_REQ_DATE", "非法的请求日期(yyyyMMdd)"),
	ILLEGAL_REQ_TIME("ILLEGAL_REQ_TIME", "非法的请求时间(HHmmss)"),
	ILLEGAL_REQ_DATE_TIME("ILLEGAL_REQ_DATE_TIME", "请求时间不能小于系统当前时间前10分钟，不能大于系统当前时间以后5分钟"),
	ILLEGAL_SIGN_TYPE("ILLEGAL_SIGN_TYPE", "非法的签名类型(signType)"),
	ILLEGAL_VERSION("ILLEGAL_VERSION", "非法的服务版本(version)"),
	ILLEGAL_SOURCETYPE("ILLEGAL_SOURCETYPE", "非法的请求源类型(sourceType)"),
	AUTH_SIGN("AUTH_SIGN", "签名验证未通过"),
	AUTH_CORP_SECRET("AUTH_CORP_SECRET", "企业尚未申请密钥"),
	SIGNTYPE_ERROR("SIGNTYPE_ERROR","当前只支持RSA2签名方式"),



	LACK_CUSTOMER_ID("LACK_CUSTOMER_ID","必须输入客户号(customerId)"),
	LACK_NAME("LACK_NAME","必须输入用户姓名(name)"),
	LACK_ID_NO("LACK_ID_NO","必须输入用户证件号码(idNo)"),
	LACK_PHONE_NAME("LACK_PHONE_NAME","必须输入客户名称(phoneName)"),
	LACK_PHONE_NUMBER("LACK_PHONE_NUMBER","必须输入用户手机号码(phoneNumber)"),
	LACK_FACE_INFO("LACK_FACE_INFO","必须输入用户人脸信息"),
	LACK_APPLY_TYPE("LACK_APPLY_TYPE","必须输入交易类型(applyType)"),
	LACK_USER_ID("LACK_USER_ID","必须输入用户号(userId)"),
	LACK_FUNDER_ID("LACK_FUNDER_ID","交易类型为商户时，必须输入资方编号(funderId)"),
	LACK_QUERY_TYPE("LACK_QUERY_TYPE","必须输入查询类型(queryType)"),
	LACK_ORGAN_ID("LACK_ORGAN_ID","必须输入机构号(organId)"),
	LACK_TYPE("LACK_TYPE","必须输入类型(type)"),
	LACK_AUTH_INFO("LACK_AUTH_INFO","必须输入实名认证信息(authInfo)"),

	LACK_ORDER_ID("LACK_ORDER_ID","订单id不能为空（orderId）"),
	;
	private String code;
	private String msg;

	ApiError(String code, String name) {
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
