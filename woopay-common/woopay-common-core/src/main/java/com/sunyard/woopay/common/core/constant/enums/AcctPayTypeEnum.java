package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 微信商户进件类型枚举
 */
public enum AcctPayTypeEnum implements EnumAware {

    /*SCAN_PAY("00", "正扫"),
    BARCODE_PAY("01", "反扫"),
    APP_PAY("10", "APP"),
    JSAPI_PAY("11", "JSAPI"),*/
    APPLET_PAY("12", "小程序"),
    H5_PAY("13", "H5");

    private String code;
    private String msg;

    private static Map<String, AcctPayTypeEnum> map;

    AcctPayTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctPayTypeEnum acctPayTypeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctPayTypeEnum);
    }

    public static AcctPayTypeEnum get(String code) {
        return map.get(code);
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }

    public static Map<String, AcctPayTypeEnum> getList() {
        return map;
    }
}
