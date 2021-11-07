package com.sunyard.woopay.service.order.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum ParamValidateError implements EnumAware {

	//参数校验
	FUNCTION_FLAG_MISS_ERROR("ORDER_SERVICE_40001001", "功能流程标志不存在！"),
	BIZ_SYS_ID_MISS_ERROR("ORDER_SERVICE_40001002", "业务系统编号不能为空！"),
	REQ_AND_PAY_ID_ALL_MISS_ERROR("ORDER_SERVICE_40001003","请求订单号和支付订单号不能同时为空！"),
	TXN_STATUS_MISS_ERROR("ORDER_SERVICE_40001004","交易状态不能为空！"),
	REF_AMT_MISS_ERROR("ORDER_SERVICE_40001005","退款金额不能为空！"),
	BACK_TIME_MISS_ERROR("ORDER_SERVICE_40001006","上游返回时间不能为空！"),
	BACK_SEQ_ID_MISS_ERROR("ORDER_SERVICE_40001007","上游返回流水号不能为空！"),
	MCH_ORD_ID_MISS_ERROR("ORDER_SERVICE_40001008","商户请求订单号不能为空！"),
	MCH_PAY_ORDER_ID_MISS_ERROR("ORDER_SERVICE_40001009","商户支付订单号不能为空！"),
	MERCHANT_ID_MISS_ERROR("ORDER_SERVICE_40001010","收款方用户号（二级商户号）不能为空！"),
	ACCT_STATUS_MISS_ERROR("ORDER_SERVICE_40001011","记账状态不能为空！"),
	ACCT_DATE_MISS_ERROR("ORDER_SERVICE_40001012","记账日期不能为空！"),
	REQ_ORD_ID_MISS_ERROR("ORDER_SERVICE_40001013","请求订单号不能为空！"),
	REF_ORD_ID_MISS_ERROR("ORDER_SERVICE_40001014","退款订单号不能为空！"),



	;
	private String code;
	private String msg;

	ParamValidateError(String code, String name) {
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
