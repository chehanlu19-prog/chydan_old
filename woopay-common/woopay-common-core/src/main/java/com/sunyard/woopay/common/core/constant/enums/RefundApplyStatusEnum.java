package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 退款申请状态枚举
 */
public enum RefundApplyStatusEnum implements EnumAware {

    NO_APPLY("00", "未申请"),
	APPLYED("01", "已申请");

    private String code;
    private String msg;

    private static Map<String, RefundApplyStatusEnum> map;

    RefundApplyStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, RefundApplyStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static RefundApplyStatusEnum get(String code) {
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

    public static Map<String, RefundApplyStatusEnum> getList() {
        return map;
    }
}
