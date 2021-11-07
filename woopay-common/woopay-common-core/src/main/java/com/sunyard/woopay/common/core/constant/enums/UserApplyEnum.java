package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户进件申请枚举
 */
public enum UserApplyEnum implements EnumAware {

    APPLY_INIT("I", "未进件"),
    APPLY_ACCEPT("A", "进件已受理"),
    APPLY_BLOCK("B", "进件已冻结"),
    APPLY_EXECUTE("E", "进件中"),
    APPLY_SUCCESS("S", "进件成功"),
    APPLY_FAIL("F", "进件失败");

    private String code;
    private String msg;

    private static Map<String, UserApplyEnum> map;

    UserApplyEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, UserApplyEnum userApplyEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, userApplyEnum);
    }

    public static UserApplyEnum get(String code) {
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
