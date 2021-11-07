package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 是否默认提现到绑定账户枚举
 */
public enum UseDafultBankEnum implements EnumAware {

    DEFAULT("0", "是"),
    NO("1", "否");

    private String code;
    private String msg;

    private static Map<String, UseDafultBankEnum> map;

    UseDafultBankEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, UseDafultBankEnum useDafultBankEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, useDafultBankEnum);
    }

    public static UseDafultBankEnum get(String code) {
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
