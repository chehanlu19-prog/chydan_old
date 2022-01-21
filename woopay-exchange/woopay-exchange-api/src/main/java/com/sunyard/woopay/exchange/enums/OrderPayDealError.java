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
	BIZ_TYPE_ERROR("40001001", "错误的支付类型"),
	ORDER_CLOSE_ERROR("40001002", "订单关闭失败"),
	ORDER_STATUS_ERROR("40001003", "当前订单状态非待支付状态，不能发起支付"),
	ORDER_END_PAY_TIME_ERROR("40001004", "订单已超时"),
	ORDER_APP_TYPE_ERROR("40001005", "订单应用类型不一致"),
	ORDER_SUB_DIFF_ERROR("40001006", "请求子单数量不一致"),
	ORDER_PAY_USER_ERROR("40001007", "订单支付用户不一致"),
	ORDER_BIZ_TYPE_ERROR("40001008", "订单业务类型不一致"),
	REFUND_ORDER_NO_ERROR("40001009", "退款订单信息不存在"),
	ORDER_NO_REF_AMT_ERROR("40001010", "请求退款金额超过订单实际交易金额"),
	ORDER_APPLY_REF_AMT_ERROR("40001011", "订单申请退款金额已超限"),
    ORDER_REQ_REPEAT_ERROR("40001012", "请求订单号重复"),
	ORDER_NO_ERROR("40001013", "订单信息不存在"),
	ORDER_SETTLE_TYPE_ERROR("40001014", "订单结算类型错误"),
	ORDER_RISK_ERROR("40001015", "订单风控失败，不能支付"),
	ORDER_CUSTOMER_ID_ERROR("40001016", "还款单的客户号与原支付单的客户号不一致！"),


	ORDER_DATA_INSERT_ERROR("40001017", "下单数据入库发生异常"),
	REQ_ORDID_IS_REPEAT("40001019","请求订单号重复"),
	PAY_AUTH_QUERY_ERROR("40001020","支付权限查找异常"),
	PAY_AUTH_QUERY_NO_ERROR("40001021","支付权限不存在"),
	PAY_CHN_ORD_CREATE_ERROR("40001022","商户线上渠道支付流水创建异常"),
	PAY_ONLINE_ORD_UPDATE_ERROR("40001023","商户线上支付流水更新异常"),
	PAY_ORD_UPDATE_ERROR("40001024","商户订单流水更新异常"),
	ORD_DIF_OVERTIME_ERROR("40001025","请求订单超时时间与原订单不一致"),
	ORD_DIF_MERCHANTID_ERROR("40001026","请求订单中收款方用户号与原订单中收款方用户号不一致"),
	ORD_DIF_MCHORDID_ERROR("40001027","请求订单中请求商户订单号与原定订单中请求商户订单号不一致"),
	ORD_DIF_SUBJECT_ERROR("40001028","请求订单中的订单标题与原订单中的订单标题不一致"),
	NO_MCH_CHANNEL_CONF_ERROR("40001018","网关渠道配置信息不存在"),
	NO_ROUTE_RULE_ERROR("40001029","路由规则不存在"),
	ORDER_LOG_NO_ERROR("40001030", "主订单信息不存在"),
	MCH_ORDER_NO_ERROR("40001031", "商户订单信息不存在"),
	MCH_PAY_ORDER_NO_ERROR("40001032", "商户线上支付订单信息不存在"),
	MCH_PAY_CHN_ORDER_NO_ERROR("40001033", "商户线上渠道支付订单信息不存在"),
	ORDER_LOG_TXN_STATUS_ERROR("40001034", "主订单交易状态异常"),
	MCH_ORDER_TXN_STATUS_ERROR("40001035", "商户订单交易状态异常"),
	MCH_PAY_ORDER_TXN_STATUS_ERROR("40001036", "商户线上支付订单交易状态异常"),
	MCH_PAY_CHN_ORDER_TXN_STATUS_ERROR("40001037", "商户线上渠道支付订单交易状态异常"),
	ORDER_LOG_ACCT_STATUS_ERROR("40001038", "主订单记账状态异常"),
	MCH_ORDER_ACCT_STATUS_ERROR("40001039", "商户订单记账状态异常"),
	MCH_PAY_ORDER_ACCT_STATUS_ERROR("40001040", "商户线上支付订单记账状态异常"),
	MCH_PAY_CHN_ORDER_ACCT_STATUS_ERROR("40001041", "商户线上渠道支付订单记账状态异常"),

	ORDER_REF_AMT_MORE_THAN_ORDER_AMT_ERROR("40001042", "请求退款金额超过原主订单剩余待退金额"),
	ORDER_REF_DIFF_USER_ORGAN("40002042", "申请退款用户与订单所属机构不一致"),
	ORDER_HAS_BEEN_REFUND_ERROR("40001043","该笔订单已退款"),
	ORDER_TXN_AMT_DIF_REF_AMT_ERROR("40001044","请求退款金额与商户支付不一致"),
	REQ_REF_ORDID_IS_REPEAT_ERROR("40001045","请求退款订单号已存在"),
	USER_INFO_NO_ERROR("40001046","未查到该用户的进件信息"),
	USER_INFO_STATUS_ERROR("40001047","该用户的进件状态异常！"),
	MERCHANT_ID_REPEAT_ERROR("40001048","子单中的收款方用户号重复！"),
	ROUTE_NO_ERROR("40001049","路由信息不存在！"),
	ORDER_FEE_AMT_DEAL_ERROR("40001050","订单手续费处理异常！"),
	BIZ_SYS_FEE_CONF_NO_ERROR("40001051","系统费率配置不存在！"),
	ORDER_SERVICE_ERROR("40001052","请求订单服务异常！"),
	OUT_ORDER_NOT_EXIST("40001052","外部订单号不存在！"),
	ROUTE_SERVICE_ERROR("40001053","请求路由服务异常！"),
	INTO_SERVICE_ERROR("40001054","请求进件服务异常！"),
	ALIPAY_SERVICE_ERROR("40001055","请求支付宝渠道服务异常！"),
	WECHAT_SERVICE_ERROR("40001056","请求微信渠道服务异常！"),
	BASE_TEX_SERVICE_ERROR("40001057","请求基础交易服务异常！"),
	REFUND_ORDERS_CREATE_ERROR("40001058","退款订单流水创建失败！"),
	CHANNEL_CONF_NO_COST_RATE_ERROR("40001059","网关渠道费率未配置！"),
	REQ_CONFIRM_ID_REPEAT_ERROR("40001060","确认结算请求流水号已存在！"),
	REQ_CONFIRM_LOG_CREATE_ERROR("40001061","确认结算请求流水创建失败！"),
	ACCT_SERVICE_ERROR("40001062","请求账户服务异常！"),
	BOA_SERVICE_ERROR("40001063","请求对账服务异常！"),
	ORDER_BEEN_PAID_ERROR("40001064","该笔订单已支付！"),
	BIZSYSID_NO_ERROR("40001065","业务系统信息不存在！"),
	DIRECTLINK_BIZSYSID_TYPE_ERROR("40001066","直连交易暂不支持合单支付下单！"),
	BIZSYSID_STATUS_ERROR("40001067","业务系统状态异常！"),
	ORDER_REF_AMT_MORE_THAN_MCH_ORDER_AMT_ERROR("40001068", "请求退款金额超过原商户订单剩余待退金额"),
	SUPPLYCHAIN_BIZSYSID_TYPE_ERROR("40001069","供应链平台交易暂不支持合单支付下单！"),
	BIZSYS_FEE_NOT_CONFIGURE("40001070","业务系统未配置提现手续费规则！"),
	CALC_WITHDRAWAL_FEE_ERROR("40001071","提现手续费计算失败！"),
	ZJB2B_SERVICE_ERROR("40001072","请求中金支付渠道服务异常！"),
	PAYYER_SAME_SELLER_ERROR("40001073","收款方用户和付款方用户不能是同一用户！"),
	CHANNEL_SERVICE_ERROR("40001074","渠道服务不可用！"),
	BIZSYS_FEE_CONFIGURE_NO_ERROR("40001075","提现手续费规则查询失败！"),
	USER_IS_BLACKLIST_ERROR("40001076","该用户存在交易风险隐患！"),
	ORDER_SCENE_INFO_UPDATE_ERROR("40001077","订单唤醒失败，场景信息更新失败！"),


	//woopay新增
	SOURCE_Id_NO_ERROR("40001078","业务系统信息不存在！"),
	OUT_ORDER_ID_IS_REPEAT("40001079","外部订单号重复"),
	ORDER_ID_NOT_EXIST("40001079","平台订单号与外部订单号必须输入一个"),
	ORI_PAY_ORDER_NO_ERROR("40001080","原支付订单不存在"),
	ORI_PAY_ORDER_REFUNDED_ERROR("40001081","原支付订单已被退款"),
	NO_SH_REPAY_ORDER_ERROR("40001082","不存在需支付的还款订单信息"),
	CREDIT_SERVICE_ERROR("40001083","请求信贷中心服务异常！"),
	NO_REPAYMENT_PLAN_ERROR("40001084","没有对应的借据还款计划"),
	REPAYMENT_PLAN_ERROR("40001085","借据还款计划生成异常"),
	ORDER_INFO_AND_REPAYMENT_PLAN_ERROR("40001086","订单信息和借据还款计划不一致"),
	ORDER_PAY_AMT_ERROR("40001087","订单应付金额和下单金额不一致"),
	OUT_ACCT_NO_NO_ERROR("40001088","不存在该出账账簿号"),
	OUT_ACCT_NO_TYPE_ERROR("40001089","该出账账簿号不是营销账簿"),
	ACCT_NO_STATUS_ERROR("40001090","账户状态异常"),
	NO_ACCT_INFO_MAIN_ERROR("40001091","账户信息查询结果为空"),
	ACCT_INFO_MAIN_NUM_ERROR("40001092","账户信息数量异常"),
	NO_ACCT_INFO_ELEC_BOOK_ERROR("40001093","电子账簿信息查询结果为空"),
	ELEC_BOOK_AND_SOURCE_ID_ERROR("40001094","电子账簿信息和所属源不匹配"),
	ELEC_BOOK_TYPE_ERROR("40001095","电子账簿类型不符"),
	LOW_USABLED_AMT_ERROR("40001096","电子账簿余额不足"),
	CREDIT_STATUS_ERROR("40001097","授信状态异常"),
	ORI_PAY_ORDER_STATUS_ERROR("40001098","原支付订单状态异常"),
	ORI_PAY_ORDER_STATUS_FAILD("40001099","原支付订单状态未支付成功"),
	NO_IP_ERROR("40001100","ip及其他设备信息不存在"),
	FREEZE_RUOTA_ERROR("40001101","额度冻结失败"),
	CUST_BORROW_APPLY_FAIL("40001102","客户借款申请异常！"),
	SUBSCRIBE_FAILD("40001052","订阅通知失败"),
	CUSTOMER_NOT_FIND("40001053","客户ID不能为空"),
	SUBSCRIBE_FAILD_PARAM_ERROR("40001053","订阅通知失败,参数值只能为1或2"),
	CUSTOMER_INFO_NOT_FUNDER("40001054","用户信息不存在"),
	REPAY_PLAN_ID_IS_REPEAT("40001055","有重复的还款计划编号"),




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
