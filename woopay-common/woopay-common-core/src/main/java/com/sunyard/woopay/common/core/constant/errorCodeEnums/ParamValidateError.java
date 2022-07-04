package com.sunyard.woopay.common.core.constant.errorCodeEnums;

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
    BASE64_DECODE_ERROR("BASE64_DECODE_ERROR", "业务数据BASE64解码失败"),
    BIZCONTENT_NOT_JSON("BIZCONTENT_NOT_JSON", "bizContent不是JSON格式"),
    REQ_REF_AMT_ERROR("REQ_REF_AMT_ERROR", "请求退款金额不合法"),
    REQ_DATE_ILL("REQ_DATE_ILL", "请求日期格式不合法"),
    REQ_TIME_ILL("REQ_TIME_ILL", "请求时间格式不合法"),
    REQ_DATE_ERROR("REQ_DATE_ERROR", "请求日期数据异常"),
    BIZSYSID_LENGTH_ERROR("BIZSYSID_LENGTH_ERROR", "请求日期数据异常"),
    ORDER_PAY_ORDERS_ERROR("ORDER_PAY_ORDERS_ERROR", "订单信息异常"),
    SUBORD_NUM_ILL_ERROR("SUBORD_NUM_ILL_ERROR", "子单数量非法（最多不超过50个）"),


    //woopay新增请求参数非空校验异常
	NO_ALIPAY_USER_ID_ERROR("NO_ALIPAY_USER_ID_ERROR", "支付宝用户号不能为空"),
	NO_WXPAY_OPEN_ID_ERROR("NO_WXPAY_OPEN_ID_ERROR", "微信的openid不能为空"),
    ORDER_PAY_NO_OUT_ORDER_ID_ERROR("ORDER_PAY_NO_OUT_ORDER_ID_ERROR", "外部订单号不能为空"),
    ORDER_PAY_NO_BIZ_CHANNEL_ERROR("ORDER_PAY_NO_BIZ_CHANNEL_ERROR", "业务渠道不能为空"),
    OUT_ORDER_ID_AND_ORDER_ID_ERROR("OUT_ORDER_ID_AND_ORDER_ID_ERROR", "外部订单号和平台订单号不能同时为空"),
    ORI_OUT_ORDER_ID_AND_ORI_ORDER_ID_ERROR("ORI_OUT_ORDER_ID_AND_ORI_ORDER_ID_ERROR", "原外部订单号和原平台订单号不能同时为空"),
    BLNG_SRC_TP_NO_ERROR("BLNG_SRC_TP_NO_ERROR", "所属源类型不能为空"),
    BLNG_SRC_ID_NO_ERROR("BLNG_SRC_ID_NO_ERROR", "所属源编号不能为空"),
    CUSTOMER_NO_ERROR("CUSTOMER_NO_ERROR", "客户编号不能为空"),
    MERCHANT_ID_NO_ERROR("MERCHANT_ID_NO_ERROR", "商户主体号不能为空"),
	IS_EXIST_HIS_TRANS_NO_ERROR("IS_EXIST_HIS_TRANS_NO_ERROR", "线上交易时是否存在历史消费不能为空"),
	MBR_ID_NO_ERROR("MBR_ID_NO_ERROR", "线上交易时会员编号不能为空"),
	ORDER_PAY_NO_DEVC_INFO_ERROR("ORDER_PAY_NO_DEVC_INFO_ERROR", "ip及其他设备信息不能为空"),
	OPEN_ID_NO_ERROR("OPEN_ID_NO_ERROR", "openId不能为空"),
	STORE_ID_ERROR("STORE_ID_ERROR", "storeId门店编号不能为空"),
	IP_FORMAT_ERROR("IP_FORMAT_ERROR", "ip地址格式不正确"),
	ORDER_PAY_NO_LOGIN_TIME_ERROR("ORDER_PAY_NO_LOGIN_TIME_ERROR", "登录时间不能为空"),
	FILE_TYPE_NO_ERROR("FILE_TYPE_NO_ERROR","文件类型不能为空"),
    ORGAN_ID_NO_ERROR("ORGAN_ID_NO_ERROR", "商户号不能为空"),
    BILL_DATE_NO_ERROR("BILL_DATE_NO_ERROR", "对账单日期不能为空"),


	//woopay新增参数非法
    OUT_ORDER_ID_ILL_ERROR("OUT_ORDER_ID_ILL_ERROR", "外部订单号{outOrderId}不合法"),
    OVER_TIME_ILL_ERROR("OVER_TIME_ILL_ERROR", "支付超时时间{overTime}不合法"),
    OVER_TIME_LENGTH_ILL_ERROR("OVER_TIME_LENGTH_ILL_ERROR", "支付超时时间不能小于5分钟，不能大于1440分钟！"),
    AMT_ILL_ERROR("AMT_ILL_ERROR", "金额不合法"),
    AMT_LESS_ZERO_ERROR("AMT_LESS_ZERO_ERROR", "金额不能小于等于零"),
    DATE_ILL("DATE_ILL", "日期格式不合法"),
    ADJUST_SOURCE_AND_ADJUST_DRCTN_ILL("ADJUST_SOURCE_AND_ADJUST_DRCTN_ILL", "调整来源和调整方向不符"),
    SUB_LIST_NUM_ERROR("SUB_LIST_NUM_ERROR", "子订单数目不符"),
    SUB_LIST_NUM_MISS("SUB_LIST_NUM_MISS", "必须输入子订单"),
	MOBILE_NUMBER_ERROR("MOBILE_NUMBER_ERROR", "手机号码不符合规则"),
	OUT_ORDER_ID_LENGTH_ERROR("OUT_ORDER_ID_LENGTH_ERROR", "外部订单号{outOrderId}长度异常"),
	ORDER_ID_LENGTH_ERROR("ORDER_ID_LENGTH_ERROR", "订单号{orderId}长度异常"),
	AMT_OUT_ERROR("AMT_OUT_ERROR", "金额{orderInfo.sumAmt}超限"),


    //请求参数非法性校验
    ORDER_AMT_LESS_ZERO_ERROR("ORDER_AMT_LESS_ZERO_ERROR", "订单金额不能小于等于零"),
    ORDER_PAY_NO_OVER_TIME_ERROR("ORDER_PAY_NO_OVER_TIME_ERROR", "支付超时时间不能小于5分钟，不能大于1440分钟！"),
    RETURNURL_ILL_ERROR("RETURNURL_ILL_ERROR", "返回地址{returnUrl}不合法"),
    NOTIFYURL_ILL_ERROR("NOTIFYURL_ILL_ERROR", "通知地址{notifyUrl}不合法"),
    QUITURL_ILL_ERROR("QUITURL_ILL_ERROR", "中断地址{quitUrl}不合法"),

    //参数非法
    PARAM_LENGTH_ERROR("PARAM_LENGTH_ERROR", "参数【%s】的长度错误"),
    PARAM_ILLEGAL_CHARACTER("PARAM_ILLEGAL_CHARACTER", "参数【%s】存在非法字符"),
    PARAM_MISS_ERROR("PARAM_MISS_ERROR", "参数【%s】必输"),
	QUANTITY_NOT_MATCH("QUANTITY_NOT_MATCH", "商品数量必须是正整数"),
	//保证金
	MISS_USABLE_AMT("MISS_USABLE_AMT","缺少冻结金额"),
	MISS_CHANGED_TIME("MISS_CHANGED_TIME","缺少变动时间"),
	MISS_FROZEN_AMT("MISS_FROZEN_AMT","缺少冻结金额"),
	MISS_DEPOSIT_RATIO("MISS_DEPOSIT_RATIO","缺少保证金比例"),
	MISS_ORDER_ID("MISS_ORDER_ID","缺少订单号"),
	MISS_REPAY_PLAN_LIST("MISS_REPAY_PLAN_LIST","缺少还款计划列表"),
	WRONG_NOTICE_TYPE("WRONG_NOTICE_TYPE","错误的通知类型"),
	MISS_CHANGE_FROZEN_AMT("MISS_CHANGE_FROZEN_AMT","缺少变动的冻结金额"),
	MISS_CHANGE_USABLE_AMT("MISS_CHANGE_USABLE_AMT","缺少变动的可用金额"),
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
