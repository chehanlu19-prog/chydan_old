package com.sunyard.woopay.common.core.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Description 统一业务处理异常定义
 * @Author : diao.w
 * @Date : 2021/1/26 9:30
 * @Version : 1.0
 */
public class PayOrderBizException extends BizException {

	private static final long serialVersionUID = 1L;
	private static final Logger log = LoggerFactory.getLogger(PayOrderBizException.class);

	//业务异常
	public static final PayOrderBizException NO_ORDER_DATA_ERROR = new PayOrderBizException("40001001", "请求订单数据不存在");
	public static final PayOrderBizException DIF_ORDER_AMT_ERROR = new PayOrderBizException("40001002", "请求订单总金额与原订单总金额不一致");
	public static final PayOrderBizException ORDER_STATUS_ERROR = new PayOrderBizException("40001003", "订单状态异常");
	public static final PayOrderBizException ORDER_END_PAY_TIME_ERROR = new PayOrderBizException("40001004", "订单已超时");
	public static final PayOrderBizException ORDER_APP_TYPE_ERROR = new PayOrderBizException("40001005", "订单应用类型不一致");
	public static final PayOrderBizException ORDER_SUB_DIFF_ERROR = new PayOrderBizException("40001006", "请求子单数量不一致");
	public static final PayOrderBizException ORDER_PAY_USER_ERROR = new PayOrderBizException("40001007", "订单支付用户不一致");
	public static final PayOrderBizException ORDER_BIZ_TYPE_ERROR = new PayOrderBizException("40001008", "订单业务类型不一致");
	public static final PayOrderBizException REFUND_ORDER_NO_ERROR = new PayOrderBizException("40001009", "退款订单信息不存在");
	public static final PayOrderBizException ORDER_NO_REF_AMT_ERROR = new PayOrderBizException("40001010", "请求退款金额超过订单实际交易金额");
	public static final PayOrderBizException ORDER_APPLY_REF_AMT_ERROR = new PayOrderBizException("40001011", "订单申请退款金额已超限");
	public static final PayOrderBizException ORDER_REQ_REPEAT_ERROR = new PayOrderBizException("40001012", "商户请求订单号重复");
	public static final PayOrderBizException ORDER_NO_ERROR = new PayOrderBizException("40001013", "订单信息不存在");
	public static final PayOrderBizException ORDER_SETTLE_TYPE_ERROR = new PayOrderBizException("40001014", "订单结算类型错误");
	public static final PayOrderBizException CREATE_TOKEN_ERROR = new PayOrderBizException("40001015", "TOKEN生成异常");
	public static final PayOrderBizException UPDATE_ORDER_STATUS_ERROR = new PayOrderBizException("40001016", "订单状态更新失败");

	public static final PayOrderBizException ORDER_DATA_INSERT_ERROR = new PayOrderBizException("40001017", "下单数据入库发生异常");
	public static final PayOrderBizException REQ_ORDID_IS_REPEAT = new PayOrderBizException("40001019","请求订单号重复");
	public static final PayOrderBizException PAY_AUTH_QUERY_ERROR = new PayOrderBizException("40001020","支付权限查找异常");
	public static final PayOrderBizException PAY_AUTH_QUERY_NO_ERROR = new PayOrderBizException("40001021","支付权限不存在");
	public static final PayOrderBizException PAY_CHN_ORD_CREATE_ERROR = new PayOrderBizException("40001022","商户线上渠道支付流水创建异常");
	public static final PayOrderBizException PAY_ONLINE_ORD_UPDATE_ERROR = new PayOrderBizException("40001023","商户线上支付流水更新异常");
	public static final PayOrderBizException PAY_ORD_UPDATE_ERROR = new PayOrderBizException("40001024","商户订单流水更新异常");
	public static final PayOrderBizException ORD_DIF_OVERTIME_ERROR = new PayOrderBizException("40001025","请求订单超时时间与原订单不一致");
	public static final PayOrderBizException ORD_DIF_MERCHANTID_ERROR = new PayOrderBizException("40001026","请求订单中收款方用户号与原订单中收款方用户号不一致");
	public static final PayOrderBizException ORD_DIF_MCHORDID_ERROR = new PayOrderBizException("40001027","请求订单中请求商户订单号与原定订单中请求商户订单号不一致");
	public static final PayOrderBizException ORD_DIF_SUBJECT_ERROR = new PayOrderBizException("40001028","请求订单中的订单标题与原订单中的订单标题不一致");
	public static final PayOrderBizException NO_MCH_CHANNEL_CONF_ERROR = new PayOrderBizException("40001029","网关渠道配置信息不存在");
	public static final PayOrderBizException NO_ROUTE_RULE_ERROR = new PayOrderBizException("40001029","路由规则不存在");
	public static final PayOrderBizException ORDER_LOG_NO_ERROR = new PayOrderBizException("40001030", "主订单信息不存在");
	public static final PayOrderBizException MCH_ORDER_NO_ERROR = new PayOrderBizException("40001031", "商户订单信息不存在");
	public static final PayOrderBizException MCH_PAY_ORDER_NO_ERROR = new PayOrderBizException("40001032", "商户线上支付订单信息不存在");
	public static final PayOrderBizException MCH_PAY_CHN_ORDER_NO_ERROR = new PayOrderBizException("40001033", "商户线上渠道支付订单信息不存在");
	public static final PayOrderBizException ORDER_LOG_TXN_STATUS_ERROR = new PayOrderBizException("40001034", "主订单交易状态异常");
	public static final PayOrderBizException MCH_ORDER_TXN_STATUS_ERROR = new PayOrderBizException("40001035", "商户订单交易状态异常");
	public static final PayOrderBizException MCH_PAY_ORDER_TXN_STATUS_ERROR = new PayOrderBizException("40001036", "商户线上支付订单交易状态异常");
	public static final PayOrderBizException MCH_PAY_CHN_ORDER_TXN_STATUS_ERROR = new PayOrderBizException("40001037", "商户线上渠道支付订单交易状态异常");
	public static final PayOrderBizException ORDER_LOG_ACCT_STATUS_ERROR = new PayOrderBizException("40001038", "主订单记账状态异常");
	public static final PayOrderBizException MCH_ORDER_ACCT_STATUS_ERROR = new PayOrderBizException("40001039", "商户订单记账状态异常");
	public static final PayOrderBizException MCH_PAY_ORDER_ACCT_STATUS_ERROR = new PayOrderBizException("40001040", "商户线上支付订单记账状态异常");
	public static final PayOrderBizException MCH_PAY_CHN_ORDER_ACCT_STATUS_ERROR = new PayOrderBizException("40001041", "商户线上渠道支付订单记账状态异常");

	public static final PayOrderBizException ORDER_REF_AMT_MORE_THAN_ORDER_AMT_ERROR = new PayOrderBizException("40001042", "请求退款金额超过订单剩余待退金额");


	public PayOrderBizException(String code, String msgFormat, Object... args) {
		super(code, msgFormat, args);
	}

	public PayOrderBizException() {
		super();
	}

	public PayOrderBizException(String message) {
		super(message);
	}

	public PayOrderBizException(String message, Throwable cause) {
		super(message, cause);
	}

	public PayOrderBizException(Throwable cause) {
		super(cause);
	}

	public PayOrderBizException print() {
		log.info("==>BizException, code:" + this.code + ", msg:" + this.msg);
		return this;
	}
}
