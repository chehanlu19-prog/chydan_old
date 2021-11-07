package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 分账交易类型枚举
 */
public enum TxnTypeEnum implements EnumAware {

    PAY("01", "支付"),
    REFUND("02", "退款");

    private String code;
    private String msg;

    private static Map<String, TxnTypeEnum> map;

    TxnTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, TxnTypeEnum txnTypeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, txnTypeEnum);
    }

    public static TxnTypeEnum get(String code) {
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
}
