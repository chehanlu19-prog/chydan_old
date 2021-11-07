package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 虚拟账交易状态枚举
 */
public enum AcctStatusEnum implements EnumAware {

    INIT("I", "未记账"),
    EXECUTE("E", "处理中"),
    SUCCESS("S", "成功"),
    PARTIALLY_SUCCEE("P", "部分成功"),
    FAIL("F", "失败"),
    REFUND("R", "已下账"),
    WAIT("W", "等待补账");

    private String code;
    private String msg;

    private static Map<String, AcctStatusEnum> map;

    AcctStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctStatusEnum acctStatusEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctStatusEnum);
    }

    public static AcctStatusEnum get(String code) {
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
