package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付状态请枚举
 */
public enum RefundTypeEnum implements EnumAware {

    PAY("00", "退支付"),
    REFUND("01", "退还款");

    private String code;
    private String msg;

    private static Map<String, RefundTypeEnum> map;

    RefundTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, RefundTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static RefundTypeEnum get(String code) {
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

    public static Map<String, RefundTypeEnum> getList() {
        return map;
    }
}
