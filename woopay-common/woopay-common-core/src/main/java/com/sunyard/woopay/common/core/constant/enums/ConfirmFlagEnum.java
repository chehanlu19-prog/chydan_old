package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 担保确认标识
 */
public enum ConfirmFlagEnum implements EnumAware {

    NO("N", "未确认"),
    YES("Y", "已确认");

    private String code;
    private String msg;

    private static Map<String, ConfirmFlagEnum> map;

    ConfirmFlagEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ConfirmFlagEnum acctFlagEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctFlagEnum);
    }

    public static ConfirmFlagEnum get(String code) {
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
