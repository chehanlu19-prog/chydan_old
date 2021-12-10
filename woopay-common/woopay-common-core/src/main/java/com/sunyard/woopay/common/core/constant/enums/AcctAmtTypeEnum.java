package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 账务资金余额类型枚举
 */
public enum AcctAmtTypeEnum implements EnumAware {

    USABLE("01", "可用余额"),
    PEND("02", "在途余额"),
    FREEZE("03", "冻结余额");

    private String code;
    private String msg;

    private static Map<String, AcctAmtTypeEnum> map;

    AcctAmtTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctAmtTypeEnum acctDrctnEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctDrctnEnum);
    }

    public static AcctAmtTypeEnum get(String code) {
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
