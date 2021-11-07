package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 虚拟账交易状态枚举
 */
public enum AcctProcessNodeEnum implements EnumAware {

    INIT("01", "无手续费"),
    ALLOCATION("02", "退回手续费"),
    REFUND("03", "等待退款下账"),
    LANUCH("04", "发起退款下账"),
    ALLOCATION_FAILD("99", "退回手续费失败");

    private String code;
    private String msg;

    private static Map<String, AcctProcessNodeEnum> map;

    AcctProcessNodeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctProcessNodeEnum acctProcessNodeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctProcessNodeEnum);
    }

    public static AcctProcessNodeEnum get(String code) {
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
