package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 信贷状态枚举值
 */
public enum QuotaChangeEnum implements EnumAware {

    FREEZE("00", "冻结"),
	DISMISS("01", "解除冻结"),
    DEDUCT("02", "扣除"),
    RECOVER("03", "恢复");

    private String code;
    private String msg;

    private static Map<String, QuotaChangeEnum> map;

    QuotaChangeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, QuotaChangeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static QuotaChangeEnum get(String code) {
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

    public static Map<String, QuotaChangeEnum> getList() {
        return map;
    }
}
