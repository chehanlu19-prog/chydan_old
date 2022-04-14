package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 还款状态枚举
 */
public enum RepayNotifyStatusEnum implements EnumAware {

    NO_NOTIFY("00", "未通知"),
	NOTIFIED("01", "已通知");

    private String code;
    private String msg;

    private static Map<String, RepayNotifyStatusEnum> map;

    RepayNotifyStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, RepayNotifyStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static RepayNotifyStatusEnum get(String code) {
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

    public static Map<String, RepayNotifyStatusEnum> getList() {
        return map;
    }
}
