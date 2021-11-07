package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 记账重试标识
 */
public enum RetryFlagEnum implements EnumAware {

    NO("N", "未重发"),
    YES("Y", "已重发");

    private String code;
    private String msg;

    private static Map<String, RetryFlagEnum> map;

    RetryFlagEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, RetryFlagEnum retryFlagEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, retryFlagEnum);
    }

    public static RetryFlagEnum get(String code) {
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
