package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 退款状态枚举
 */
public enum ChargeOffStatusEnum implements EnumAware {

    WAIT_ACCT("1", "待落账"),
	ACCTING("2", "落账中"),
	ACCT_SUCCESS("3", "已落账");

    private String code;
    private String msg;

    private static Map<String, ChargeOffStatusEnum> map;

    ChargeOffStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ChargeOffStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ChargeOffStatusEnum get(String code) {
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

    public static Map<String, ChargeOffStatusEnum> getList() {
        return map;
    }
}
