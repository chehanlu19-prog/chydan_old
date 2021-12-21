package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 通知信贷状态枚举
 */
public enum NotifyCreditStatusEnum implements EnumAware {

    WAIT_NOTIFY("1", "待通知"),
    MCH_NOTIFY_SUCCESS("2", "商户退款"),
	CUST_NOTIFY_SUCCESS("3", "客户退款");

    private String code;
    private String msg;

    private static Map<String, NotifyCreditStatusEnum> map;

    NotifyCreditStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, NotifyCreditStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static NotifyCreditStatusEnum get(String code) {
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

    public static Map<String, NotifyCreditStatusEnum> getList() {
        return map;
    }
}
