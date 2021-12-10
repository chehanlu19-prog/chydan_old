package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 电子账簿状态枚举
 */
public enum AcctBookStatusEnum implements EnumAware {

    NORMAL("00", "正常"),
    FREEZE("01", "冻结"),
    NOT_IN("02", "禁止入账"),
    NOT_OUT("03", "禁止出账"),
    APPLY("04", "申请中"),
    CANCEL("05", "注销");

    private String code;
    private String msg;

    private static Map<String, AcctBookStatusEnum> map;

    AcctBookStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctBookStatusEnum acctDrctnEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctDrctnEnum);
    }

    public static AcctBookStatusEnum get(String code) {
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
