package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付方式枚举
 */
public enum GateBankEnum implements EnumAware {

    WECHATPAY_QR("WECHATPAY_QR", "条码支付"),
    WECHATPAY_SCAN("WECHATPAY_SCAN", "扫码支付"),
    WECHATPAY_APP("WECHATPAY_APP", "APP支付"),
    WECHATPAY_H5("WECHATPAY_H5", "H5支付"),
    WECHATPAY_JSAPI("WECHATPAY_JSAPI", "公众号支付"),
    WECHATPAY_MINI("WECHATPAY_MINI", "小程序支付"),
    WECHATPAY_WEB("WECHATPAY_WEB", "网页支付"),

    ALIPAY_QR("ALIPAY_QR", "条码支付"),
    ALIPAY_SCAN("ALIPAY_SCAN", "扫码支付"),
    ALIPAY_APP("ALIPAY_APP", "APP支付"),
    ALIPAY_WAP("ALIPAY_WAP", "H5支付"),
    ALIPAY_MINI("ALIPAY_MINI", "小程序支付"),
    ALIPAY_LIFE("ALIPAY_LIFE", "生活号支付"),
    ALIPAY_WEB("ALIPAY_WEB", "网页支付"),

    ZJPAY_WEB("ZJPAY_WEB", "中金网页支付"),
    ;

    private String code;
    private String msg;

    private static Map<String, GateBankEnum> map;

    GateBankEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, GateBankEnum acctTypeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
    }

    public static GateBankEnum get(String code) {
        return map.get(code);
    }

    public static String getMsg(String code) {
        if(null == map.get(code)){
            return null;
        }
        return map.get(code).getMsg();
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
