package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 交易资金到账标识
 */
public enum ArrivalFlagEnum implements EnumAware {

    NO("N", "未到账"),
    YES("Y", "已到账");

    private String code;
    private String msg;

    private static Map<String, ArrivalFlagEnum> map;

    ArrivalFlagEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ArrivalFlagEnum acctFlagEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctFlagEnum);
    }

    public static ArrivalFlagEnum get(String code) {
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
