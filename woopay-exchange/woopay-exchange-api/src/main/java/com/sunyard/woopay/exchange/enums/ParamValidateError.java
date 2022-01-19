package com.sunyard.woopay.exchange.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum ParamValidateError implements EnumAware {

    LACK_SIGN_TRANS_CODE("LACK_SIGN_TRANS_CODE", "必须输入交易码(transCode)"),
    LACK_SIGN_TYPE("LACK_SIGN_TYPE", "必须输入签名类型(signType)"),
    LACK_REQ_DATE("LACK_REQ_DATE", "必须输入请求日期(reqDate)"),
    LACK_REQ_TIME("LACK_REQ_TIME", "必须输入请求时间(reqTime)"),
    LACK_VERSION("LACK_VERSION", "必须输入服务版本号(version)"),
    LACK_BIZ_CONTENT("LACK_BIZ_CONTENT", "必须输入业务参数(bizContent)"),
    LACK_SIGN("LACK_SIGN", "必须输入签名(sign)"),
    ILLEGAL_REQ_DATE("ILLEGAL_REQ_DATE", "非法的请求日期(yyyyMMdd)"),
    ILLEGAL_REQ_TIME("ILLEGAL_REQ_TIME", "非法的请求时间(HHmmss)"),
    ILLEGAL_SIGN_TYPE("ILLEGAL_SIGN_TYPE", "非法的签名类型(signType)"),
    ILLEGAL_VERSION("ILLEGAL_VERSION", "非法的服务版本(version)"),
    AUTH_SIGN("AUTH_SIGN", "签名验证未通过"),
    AUTH_CORP_SECRET("AUTH_CORP_SECRET", "企业尚未申请密钥"),


    // 传递参数合法性校验异常（例如正则长度校验等）
    BASE64_DECODE_ERROR("40002001", "业务数据BASE64解码失败"),
    BIZCONTENT_NOT_JSON("40002002", "bizConten不是JSON格式"),
    REQ_REF_AMT_ERROR("20010003", "请求退款金额不合法"),
    REQ_DATE_ILL("20010004", "请求日期格式不合法"),
    REQ_TIME_ILL("20010005", "请求时间格式不合法"),
    REQ_DATE_ERROR("20010006", "请求日期数据异常"),
    BIZSYSID_LENGTH_ERROR("20010006", "请求日期数据异常"),
    ORDER_PAY_ORDERS_ERROR("40001013", "订单信息异常"),
    SUBORD_NUM_ILL_ERROR("40001014", "子单数量非法（最多不超过50个）"),


    //请求参数非空校验异常
    ORDER_PAY_NO_REQ_ORD_ID_ERROR("40001001", "请求订单号不能为空"),
    ORDER_PAY_NO_RETURN_URL_ERROR("40001002", "返回地址不能为空"),
    ORDER_PAY_NO_BIZ_TYPE_ERROR("40001003", "业务类型不能为空"),
    ORDER_PAY_NO_TERMINAL_TYPE_ERROR("40001004", "终端类型不能为空"),
    ORDER_PAY_NO_APP_TYPE_ERROR("40001005", "应用类型不能为空"),
    ORDER_PAY_NO_MCH_ORD_ID_ERROR("40001006", "商户请求订单号不能为空"),
    ORDER_PAY_NO_SUBJECT_ERROR("40001007", "订单标题不能为空"),
    ORDER_PAY_NO_DESCRIPTION_ERROR("40001008", "商品描述信息不能为空"),
    ORDER_PAY_NO_ORD_AMT_ERROR("40001009", "订单金额不能为空"),
    ORDER_PAY_NO_SELLER_ID_ERROR("40001010", "收款方用户号不能为空"),
    ORDER_PAY_NO_PAYER_ID_ERROR("40001011", "付款方用户号不能为空"),
    NO_ALIPAY_USER_ID_ERROR("40001014", "支付宝用户号不能为空"),
    NO_WXPAY_OPEN_ID_ERROR("40001014", "微信的openid不能为空"),
    ORDER_REF_NO_REQ_REF_ORD_ID_ERROR("40001015", "请求退款单号不能为空"),
    ORDER_NO_REQ_GUARANT_ORD_ID_ERROR("40001016", "请求确认结算流水号不能为空"),
    REQ_DATA_ERROR("40001017", "商户请求订单号和商户支付订单号不能同时为空"),
    REQ_DATA_NO_REQ_AND_PAY_ORD_ID_ERROR("40001018", "请求订单号和支付订单号不能同时为空"),
    REQ_CONFIRM_ID_ERROR("40001019", "确认结算请求流水号不能为空"),
    OVER_TIME_NO_ERROR("40001020", "超时时间不能为空"),
    ORDER_INFO_ERROR("40001021", "订单信息{generalOrderInfo}不能为空"),
    SCENE_INFO_ERROR("40001022", "场景信息{sceneInfoDto}不能为空"),
    ORDER_INFO_NULL_ERROR("40001023", "订单信息{orderInfo}不能为空"),
    SUB_ORDER_LIST_NULL_ERROR("40001024", "子订单信息数组{subOrders}不能为空"),
    SUB_ORDER_INFO_NULL_ERROR("40001025", "子订单信息{subOrderInfoDto}不能为空"),
    REQ_FEF_AND_REF_ORD_ID_NULL_ERROR("40001026", "请求退款订单号和退款订单号不能同时为空"),
    ORDER_AMT_NULL_ERROR("40001027", "金额不能为空"),
    REQ_WITH_DRAWAL_ID_NULL_ERROR("40001028", "提现请求订单号不能为空"),
    BIZ_USR_ID_NULL_ERROR("40001029", "业务系统用户号不能为空"),
    BANK_ACCT_INFO_NULL_ERROR("40001030", "银行信息不能为空"),
    BANK_ACCT_NO_NULL_ERROR("40001031", "银行账号不能为空"),
    BANK_BRANCH_CODE_NULL_ERROR("40001032", "开户银行联行号不能为空"),
    BANK_CODE_NULL_ERROR("40001033", "开户银行编号不能为空"),
    OPEN_ACCT_NAME_NULL_ERROR("40001034", "开户名称不能为空"),
    MOBILE_NUMBER_NULL_ERROR("40001035", "手机号码不能为空"),
    BALANCE_ID_NULL_ERROR("40001036", "电子账簿不能为空"),
    REQ_WITH_DRAWAL_ID_AND_WITH_DRAWALS_ID_NULL_ERROR("40001037", "提现请求订单号和平台记账订单号不能同时为空"),
    BILL_TYPE_NULL_ERROR("40001038", "对账单类型不能为空"),
    BOA_DATE_NULL_ERROR("40001039", "对账日期不能为空"),


    //woopay新增请求参数非空校验异常
    ORDER_PAY_NO_OUT_ORDER_ID_ERROR("40001040", "外部订单号不能为空"),
    ORDER_PAY_NO_BIZ_CHANNEL_ERROR("40001041", "业务渠道不能为空"),
	ORDER_PAY_BIZ_CHANNEL_ERROR("40001041", "业务渠道输入值错误，只能是03"),
    ORDER_PAY_NO_BIZ_SENCES_ERROR("40001042", "支付场景不能为空"),
    ORDER_INFO_SUBJECT_NULL_ERROR("40001043", "订单标题不能为空"),
    ORDER_INFO_MERCHANT_ID_NULL_ERROR("40001044", "商户编号不能为空"),
    ORDER_INFO_SUM_AMT_NULL_ERROR("40001045", "订单总金额不能为空"),
    ORDER_INFO_DESCRIPTION_NO_NULL_ERROR("40001046", "商品描述不能为空"),
    OUT_ORDER_ID_AND_ORDER_ID_ERROR("40001047", "外部订单号和平台订单号不能同时为空"),
    ORDER_REFUND_NO_SOURCE_ERROR("40001048", "来源不能为空"),
    ORDER_REFUND_NO_OPERATOR_ID_ERROR("40001049", "操作者编号不能为空"),
    ORI_OUT_ORDER_ID_AND_ORI_ORDER_ID_ERROR("40001050", "原外部订单号和原平台订单号不能同时为空"),
    ORDER_REFUND_NO_OUT_RFUND_ORD_Id_ERROR("40001051", "外部退款订单号不能为空"),
    BLNG_SRC_TP_NO_ERROR("40001052", "所属源类型不能为空"),
    BLNG_SRC_ID_NO_ERROR("40001053", "所属源编号不能为空"),
    CUSTOMER_NO_ERROR("40001054", "客户编号不能为空"),
    ORDER_NO_ERROR("40001055", "订单编号不能为空"),
    ADJUST_SOURCE_NO_ERROR("40001056", "调整流水源不能为空"),
    ADJUST_MKT_ID_NO_ERROR("40001057", "调整流水编号不能为空"),
    ADJUST_MKT_AMT_NO_ERROR("40001058", "调整流水调整值不能为空"),
    ADJUST_DRCTN_NO_ERROR("40001059", "调整方向不能为空"),
    OUT_ACCT_NO_NO_ERROR("40001060", "出账账簿号不能为空"),
    PAYMETHID_NO_ERROR("40001061", "支付方式编号不能为空"),
    ACCT_NO_NO_ERROR("40001062", "账簿号不能为空"),
    BK_ACCT_ID_NO_ERROR("40001063", "银行收款账户编号不能为空"),
    MERCHANT_ID_NO_ERROR("40001064", "商户主体号不能为空"),
    ORDER_INFO_DISABLE_STG_NULL_ERROR("40001065", "禁用分期标识不能为空"),
    USER_ID_NO_ERROR("40001066", "用户id不能为空"),
    QUERY_TYPE_NO_ERROR("40001067", "查询类型不能为空"),
	QUERY_TYPE_NO_EXIST("40001067", "查询类型不存在"),
    PAGE_NO_ILL("40001068", "当前页数必须是正整数"),
    PAGE_SIZE_ILL("40001069", "查询笔数必须是正整数"),
	IS_EXIST_HIS_TRANS_NO_ERROR("40001070", "线上交易时是否存在历史消费不能为空"),
	MBR_ID_NO_ERROR("40001071", "线上交易时会员编号不能为空"),
	ORDER_PAY_NO_DEVC_INFO_ERROR("40001072", "ip及其他设备信息不能为空"),
	OPEN_ID_NO_ERROR("40001073", "openId不能为空"),
	STORE_ID_ERROR("40001074", "storeId门店编号不能为空"),
	IP_FORMAT_ERROR("40001075", "ip地址格式不正确"),
	ORDER_PAY_NO_LOGIN_TIME_ERROR("40001076", "登录时间不能为空"),


	//woopay新增参数非法
    OUT_ORDER_ID_ILL_ERROR("40002011", "外部订单号{outOrderId}不合法"),
    OVER_TIME_ILL_ERROR("40002012", "支付超时时间{overTime}不合法"),
    OVER_TIME_LENGTH_ILL_ERROR("40002013", "支付超时时间不能小于5分钟，不能大于1440分钟！"),
    AMT_ILL_ERROR("40002014", "金额不合法"),
    AMT_LESS_ZERO_ERROR("40002015", "金额不能小于等于零"),
    DATE_ILL("20010016", "日期格式不合法"),
    ADJUST_SOURCE_AND_ADJUST_DRCTN_ILL("20010017", "调整来源和调整方向不符"),
    SUB_LIST_NUM_ERROR("20010018", "子订单数目不符"),
    SUB_LIST_NUM_MISS("20010020", "必须输入子订单"),
	MOBILE_NUMBER_ERROR("20010019", "手机号码不符合规则"),
	OUT_ORDER_ID_LENGTH_ERROR("40002012", "外部订单号{outOrderId}长度异常"),
	ORDER_ID_LENGTH_ERROR("40002013", "订单号{orderId}长度异常"),
	AMT_OUT_ERROR("4002016", "金额{orderInfo.sumAmt}超限"),


    //请求参数非法性校验
    ORDER_AMT_LESS_ZERO_ERROR("40002101", "订单金额不能小于等于零"),
    ORDER_PAY_NO_OVER_TIME_ERROR("40002102", "支付超时时间不能小于5分钟，不能大于1440分钟！"),
    ORDER_AMT_ILL_ERROR("40002103", "主单总交易金额不合法"),
    MCH_ORDER_AMT_ILL_ERROR("40002103", "商户子单交易金额不合法"),
    DESCRIPTION_ILL_ERROR("40002104", "商户描述信息{description}不合法"),
    ORD_AMT_AND_MCH_ORD_AMT_ILL_ERROR("40002105", "订单总金额与各商户交易金额总计不一致"),
    SUBJECT_ILL_ERROR("40002106", "订单标题{subject}不合法"),
    RETURNURL_ILL_ERROR("40002107", "返回地址{returnUrl}不合法"),
    NOTIFYURL_ILL_ERROR("40002108", "通知地址{notifyUrl}不合法"),
    QUITURL_ILL_ERROR("40002109", "中断地址{quitUrl}不合法"),
    USE_DEFAULT_BANK_ILL_ERROR("40002110", "是否默认提现到绑定账户{useDafultBank}不合法"),
    BANK_ACCT_TYPE_ILL_ERROR("40002111", "银行账户类型{bankAcctType}不合法"),


    //参数非法
    APP_TYPE_ILLEGAL("40002001", "应用类型{appType}非法"),
    BIZ_TYPE_ILLEGAL("40002002", "业务类型{bizType}非法"),
    TERMINAL_TYPE_ILLEGAL("40002003", "终端类型{terminalType}非法"),
    SETTLE_TYPE_ILLEGAL("40002004", "结算类型{settleType}非法"),

    OVER_TIME_ILLEGAL("40002005", "超时时间{overTime}非法"),
    REQ_ORDER_ID_ILLEGAL("40002006", "请求订单号{reqOrdId}非法"),
    MCH_ORDER_ID_ILLEGAL("40002007", "商户请求订单号{mchOrdId}非法"),
    TERMINAL_AND_APPTPE_ILLEGAL("40002008", "应用类型{appType}与终端类型{terminalType}关系不匹配"),

    BILL_TYPE_ILLEGAL("40002009", "账单类型{billType}非法"),
    BOA_DATE_ILLEGAL("40002010", "对账日期{boaDate}非法"),

    PARAM_LENGTH_ERROR("PARAM_LENGTH_ERROR", "参数【%s】的长度错误"),
    PARAM_ILLEGAL_CHARACTER("PARAM_ILLEGAL_CHARACTER", "参数【%s】存在非法字符"),
    PARAM_MISS_ERROR("PARAM_MISS_ERROR", "参数【%s】必输"),
	QUANTITY_NOT_MATCH("40002011", "商品数量必须是正整数"),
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
