package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 信贷状态枚举值
 */
public enum QuotaUpdateEnum implements EnumAware {

    FREEZE("00", "额度冻结"),
	DISMISS("01", "取消冻结"),
    DEDUCT("02", "额度扣除");

    private String code;
    private String msg;

    private static Map<String, QuotaUpdateEnum> map;

    QuotaUpdateEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, QuotaUpdateEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static QuotaUpdateEnum get(String code) {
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

    public static Map<String, QuotaUpdateEnum> getList() {
        return map;
    }
}
