package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 虚拟账交易类型枚举
 */
public enum AcctTypeEnum implements EnumAware {

    GUARANTEE("D", "担保交易"),
    IMMEDIATE("C", "即时到账");

    private String code;
    private String msg;

    private static Map<String, AcctTypeEnum> map;

    AcctTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctTypeEnum acctTypeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
    }

    public static AcctTypeEnum get(String code) {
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
