package com.sunyard.woopay.service.merchant.manager.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付方式枚举
 */
public enum PayTypeEnum implements EnumAware {

    WECHATPAY_QR("0", "WECHATPAY_QR"),
    WECHATPAY_SCAN("0", "WECHATPAY_SCAN"),
    WECHATPAY_APP("WECHATPAY_APP", "WECHATPAY_APP"),
    WECHATPAY_H5("WECHATPAY_H5", "WECHATPAY_H5"),
    WECHATPAY_JSAPI("WECHATPAY_JSAPI", "WECHATPAY_JSAPI"),
    WECHATPAY_MINI("WECHATPAY_MINI", "WECHATPAY_MINI"),
    WECHATPAY_WEB("WECHATPAY_WEB", "WECHATPAY_WEB"),

    ALIPAY_QR("0", "ALIPAY_QR"),
    ALIPAY_SCAN("0", "ALIPAY_SCAN"),
    ALIPAY_APP("ALIPAY_APP", "ALIPAY_APP"),
    ALIPAY_WAP("ALIPAY_WAP", "ALIPAY_WAP"),
    ALIPAY_PC("ALIPAY_PC", "ALIPAY_PC"),
    ALIPAY_MINI("ALIPAY_MINI", "ALIPAY_MINI"),
    ALIPAY_LIFE("ALIPAY_LIFE", "ALIPAY_LIFE"),
    ALIPAY_WEB("ALIPAY_WEB", "ALIPAY_WEB"),

    CUP_APP("0", "CUP_APP"),
    CUP_WAP("0", "CUP_WAP"),
    CUP_PC("0", "CUP_PC"),
    CUP_QR("0", "CUP_QR"),
    CUP_SCAN("0", "CUP_SCAN"),
    CUP_APPLE_PAY("0", "CUP_APPLE_PAY"),
    CUP_B2B("0", "CUP_B2B"),
    ;

    private String code;
    private String msg;

    private static Map<String, PayTypeEnum> map;

    PayTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, PayTypeEnum acctTypeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
    }

    public static PayTypeEnum get(String code) {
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
