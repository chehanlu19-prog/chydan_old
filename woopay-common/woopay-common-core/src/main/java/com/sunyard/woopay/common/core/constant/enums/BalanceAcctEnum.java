package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 电子账簿枚举
 */
public enum BalanceAcctEnum implements EnumAware {

    FROZEN_YES("C", "已冻结"),
    FROZEN_NO("N", "未冻结");

    private String code;
    private String msg;

    private static Map<String, BalanceAcctEnum> map;

    BalanceAcctEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BalanceAcctEnum balanceAcctEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, balanceAcctEnum);
    }

    public static BalanceAcctEnum get(String code) {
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
