package com.sunyard.woopay.exchange.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum OrderPayDealError implements EnumAware {

	//业务异常
	ORDER_CLOSE_ERROR("40001002", "订单关闭失败"),
	ORDER_STATUS_ERROR("40001003", "当前订单状态非待支付状态，不能发起支付"),
	ORDER_NO_ERROR("40001013", "订单信息不存在"),
	ORDER_RISK_ERROR("40001015", "订单风控失败，不能支付"),
	ORDER_CUSTOMER_ID_ERROR("40001016", "还款单的客户号与原支付单的客户号不一致！"),
	ORDER_RISK_SPEND_STATUS_ERROR("40001003", "当前订单状态未做支用，不能发起支付"),


	ORDER_REF_DIFF_USER_ORGAN("40002042", "申请退款用户与订单所属机构不一致"),
	ORDER_SERVICE_ERROR("40001052","请求订单服务异常！"),
	ORDER_UPDATE_ERROR("40001055","更新订单信息异常！"),
	BASE_TEX_SERVICE_ERROR("40001057","请求基础交易服务异常！"),
	USER_IS_BLACKLIST_ERROR("40001076","该用户存在交易风险隐患！"),

	//woopay新增
	OUT_ORDER_ID_IS_REPEAT("40001079","外部订单号重复"),
	ORDER_ID_NOT_EXIST("40001079","平台订单号与外部订单号必须输入一个"),
	ORI_PAY_ORDER_NO_ERROR("40001080","原支付订单不存在"),
	NO_SH_REPAY_ORDER_ERROR("40001082","不存在需支付的还款订单信息"),
	NO_REPAYMENT_PLAN_ERROR("40001084","没有对应的借据还款计划"),
	ORDER_PAY_AMT_ERROR("40001087","订单应付金额和下单金额不一致"),
	NO_ACCT_INFO_MAIN_ERROR("40001091","账户信息查询结果为空"),
	ACCT_INFO_MAIN_NUM_ERROR("40001092","账户信息数量异常"),
	NO_IP_ERROR("40001100","ip及其他设备信息不存在"),
	SUBSCRIBE_FAILD("40001052","订阅通知失败"),
	QUERY_SUBSCRIBE_FAILD("40001052","查询订阅通知失败"),
	CUSTOMER_NOT_FIND("40001053","客户ID不能为空"),
	SUBSCRIBE_FAILD_PARAM_ERROR("40001053","订阅通知失败,参数值只能为1或2"),
	CUSTOMER_INFO_NOT_FUNDER("40001054","用户信息不存在"),
	REPAY_PLAN_ID_IS_REPEAT("40001055","有重复的还款计划编号"),
	REPAY_PLAN_CREATE_ERROR("40001058","生成借据还款计划及额度扣除异常"),

	SYSTEM_ERROR("40001099","系统异常"),


	;
	private String code;
	private String msg;

	OrderPayDealError(String code, String name) {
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
