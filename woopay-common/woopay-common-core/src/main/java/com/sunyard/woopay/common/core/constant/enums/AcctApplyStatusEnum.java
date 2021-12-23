package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 开户申请状态类型枚举
 */
public enum AcctApplyStatusEnum implements EnumAware {

    PROCESS("P", "处理中"),
    SMSCODE("A", "短信验证"),
    PAYMENT("B", "打款验证"),
    SUCCESS("S", "成功"),
    FAILED("F", "失败"),;

    private String code;
    private String msg;

    private static Map<String, AcctApplyStatusEnum> map;

    AcctApplyStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctApplyStatusEnum acctDrctnEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctDrctnEnum);
    }

    public static AcctApplyStatusEnum get(String code) {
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
