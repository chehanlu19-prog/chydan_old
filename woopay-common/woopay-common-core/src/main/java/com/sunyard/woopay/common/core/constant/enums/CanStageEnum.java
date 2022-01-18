package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 是否分期枚举值
 */
public enum CanStageEnum implements EnumAware {

    YES("Y", "可分期"),
    NO("N", "不可分期");

    private String code;
    private String msg;

    private static Map<String, CanStageEnum> map;

    CanStageEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CanStageEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static CanStageEnum get(String code) {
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

    public static Map<String, CanStageEnum> getList() {
        return map;
    }
}
