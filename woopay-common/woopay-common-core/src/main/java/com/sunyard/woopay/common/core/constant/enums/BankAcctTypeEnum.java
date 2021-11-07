package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 银行账号类型枚举
 */
public enum BankAcctTypeEnum implements EnumAware {

    PRIVATE("1", "对私账户"),
    PUBLIC("2", "对公账户");

    private String code;
    private String msg;

    private static Map<String, BankAcctTypeEnum> map;

    BankAcctTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BankAcctTypeEnum bankAcctTypeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, bankAcctTypeEnum);
    }

    public static BankAcctTypeEnum get(String code) {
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
