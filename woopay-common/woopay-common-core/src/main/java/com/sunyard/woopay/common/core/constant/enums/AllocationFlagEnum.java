package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 分账标识
 */
public enum AllocationFlagEnum implements EnumAware {

    NO("N", "未分账"),
    FAILD("F", "分账失败"),
    EXECUTE("E", "分账中"),
    YES("Y", "已分账");

    private String code;
    private String msg;

    private static Map<String, AllocationFlagEnum> map;

    AllocationFlagEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AllocationFlagEnum acctFlagEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctFlagEnum);
    }

    public static AllocationFlagEnum get(String code) {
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
