package com.sunyard.woopay.common.core.util.enums;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum OrderPayDealError implements EnumAware {

    //业务异常
    NO_ORDER_DATA_ERROR("40001001", "请求订单数据不存在"),
    DIF_ORDER_AMT_ERROR("40001002", "请求订单总金额与原订单总金额不一致"),
    ORDER_STATUS_ERROR("40001003", "订单状态异常"),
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
    CREATE_TOKEN_ERROR("40001015", "TOKEN生成异常"),
    UPDATE_ORDER_STATUS_ERROR("40001016", "订单状态更新失败"),

    ORDER_DATA_INSERT_ERROR("40001017", "下单数据入库发生异常"),
    REQ_ORDID_IS_REPEAT("REQ_ORDID_IS_REPEAT", "请求订单号重复"),
    USER_NOT_LOGIN("USER_NOT_LOGIN", "用户未登录"),
    USER_NO_AUTH("USER_NO_AUTH", "用户无权限"),
    BOOK_QUERY_FAIL("BOOK_QUERY_FAIL", "电子账簿查询失败"),
    BOOK_NOT_EXIST("BOOK_NOT_EXIST", "电子账簿不存在"),
    GALLERY_ORDER_FAIL("GALLERY_ORDER_FAIL", "通道下单失败"),
    GALLERY_ORDER_RECORD_FAIL("GALLERY_ORDER_RECORD_FAIL", "通道流水记录失败"),
    GALLERY_ORDER_UPDATE_FAIL("GALLERY_ORDER_UPDATE_FAIL", "通道流水更新失败"),
    ORDER_RECORD_FAIL("ORDER_RECORD_FAIL", "订单记录失败"),
    ORDER_UPDATE_FAIL("ORDER_UPDATE_FAIL", "订单更新失败"),
    MERCHANT_STATUS_ABNORMAL("MERCHANT_STATUS_ABNORMAL", "商户状态异常"),
    MERCHANT_ACCT_STATUS_ABNORMAL("MERCHANT_ACCT_STATUS_ABNORMAL", "商户开户状态异常"),
    MERCHANT_NOT_EXIST("MERCHANT_NOT_EXIST", "商户不存在"),
    MERCHANT_ROUTE_NOT_EXIST("MERCHANT_ROUTE_NOT_EXIST", "商户路由不存在"),
    MERCHANT_ROUTE_STATUS_ABNORMAL("MERCHANT_ROUTE_STATUS_ABNORMAL", "商户路由状态异常"),
    MERCHANT_CREDIT_STATUS_ABNORMAL("MERCHANT_CREDIT_STATUS_ABNORMAL", "商户授信状态异常"),
    STAGE_CALC_ABNORMAL("STAGE_CALC_ABNORMAL", "分期信息计算异常"),
    PAY_AUTH_QUERY_ERROR("40001020", "支付权限查找异常"),
    PAY_AUTH_QUERY_NO_ERROR("40001021", "支付权限不存在"),
    PAY_CHN_ORD_CREATE_ERROR("40001022", "商户线上渠道支付流水创建异常"),
    PAY_ONLINE_ORD_UPDATE_ERROR("40001023", "商户线上支付流水更新异常"),
    PAY_ORD_UPDATE_ERROR("40001024", "商户订单流水更新异常"),
    ORD_DIF_OVERTIME_ERROR("40001025", "请求订单超时时间与原订单不一致"),
    ORD_DIF_MERCHANTID_ERROR("40001026", "请求订单中收款方用户号与原订单中收款方用户号不一致"),
    ORD_DIF_MCHORDID_ERROR("40001027", "请求订单中请求商户订单号与原定订单中请求商户订单号不一致"),
    ORD_DIF_SUBJECT_ERROR("40001028", "请求订单中的订单标题与原订单中的订单标题不一致"),
    NO_MCH_CHANNEL_CONF_ERROR("40001029", "网关渠道配置信息不存在"),
    NO_ROUTE_RULE_ERROR("40001029", "路由规则不存在"),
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

    ORDER_REF_AMT_MORE_THAN_ORDER_AMT_ERROR("40001042", "请求退款金额超过订单剩余待退金额"),
    ORDER_HAS_BEEN_REFUND_ERROR("40001043", "该笔订单已退款"),
    ORDER_TXN_AMT_DIF_REF_AMT_ERROR("40001044", "请求退款金额与商户支付不一致"),
    REQ_REF_ORDID_IS_REPEAT_ERROR("40001045", "请求退款订单号已存在"),
    USER_INFO_NO_ERROR("40001046", "未查到该用户的进件信息"),
    USER_INFO_STATUS_ERROR("40001047", "该用户的进件状态异常！"),
    MERCHANT_ID_REPEAT_ERROR("40001048", "子单中的收款方用户号重复！"),
    ROUTE_NO_ERROR("40001049", "路由信息不存在！"),
    ORDER_FEE_AMT_DEAL_ERROR("40001050", "订单手续费处理异常！"),
    BIZ_SYS_FEE_CONF_NO_ERROR("40001051", "系统费率配置不存在！"),
	STORE_ERROR("40001052","门店不存在！");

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
