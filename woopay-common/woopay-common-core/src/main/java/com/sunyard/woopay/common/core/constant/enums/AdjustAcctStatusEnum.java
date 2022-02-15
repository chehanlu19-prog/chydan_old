package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 还款状态枚举
 */
public enum AdjustAcctStatusEnum implements EnumAware {

	REGISTERED("0", "已登记"),
    ADJUSTED("1", "已调整"),
	BACK("2", "已退回"),
	CLOSED("3", "已关闭");

    private String code;
    private String msg;

    private static Map<String, AdjustAcctStatusEnum> map;

    AdjustAcctStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AdjustAcctStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static AdjustAcctStatusEnum get(String code) {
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

    public static Map<String, AdjustAcctStatusEnum> getList() {
        return map;
    }
}
