package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一状态属性枚举
 */
public enum SysStatusEnum implements EnumAware {

    NORMAL("N", "正常"),
    CLOSE("C", "关闭");

    private String code;
    private String msg;

    private static Map<String, SysStatusEnum> map;

    SysStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, SysStatusEnum orderTxnStatus) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, orderTxnStatus);
    }

    public static SysStatusEnum get(String code) {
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
