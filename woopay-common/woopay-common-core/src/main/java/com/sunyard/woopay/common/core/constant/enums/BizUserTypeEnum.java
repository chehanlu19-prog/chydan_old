package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 业务系统用户类型枚举
 */
public enum BizUserTypeEnum implements EnumAware {

    PERSON("P", "个人用户"),
    MERCHANT("A", "二级商户");

    private String code;
    private String msg;

    private static Map<String, BizUserTypeEnum> map;

    BizUserTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BizUserTypeEnum bizUserTypeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, bizUserTypeEnum);
    }

    public static BizUserTypeEnum get(String code) {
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
