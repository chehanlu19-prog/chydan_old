package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 信贷状态枚举值
 */
public enum UserTypeEnum implements EnumAware {

    MCH_TYPE("M", "商户"),
    CUST_TYPE("C", "客户");

    private String code;
    private String msg;

    private static Map<String, UserTypeEnum> map;

    UserTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, UserTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static UserTypeEnum get(String code) {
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

    public static Map<String, UserTypeEnum> getList() {
        return map;
    }
}
