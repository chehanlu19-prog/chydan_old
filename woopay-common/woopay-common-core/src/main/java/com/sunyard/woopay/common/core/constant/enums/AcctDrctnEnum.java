package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 账务动账方向枚举
 */
public enum AcctDrctnEnum implements EnumAware {

    IN("+", "进账"),
    OUT("-", "出账");

    private String code;
    private String msg;

    private static Map<String, AcctDrctnEnum> map;

    AcctDrctnEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctDrctnEnum acctDrctnEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctDrctnEnum);
    }

    public static AcctDrctnEnum get(String code) {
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
