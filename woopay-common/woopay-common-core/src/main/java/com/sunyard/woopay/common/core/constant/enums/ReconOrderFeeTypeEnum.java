package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单类型枚举
 */
public enum ReconOrderFeeTypeEnum implements EnumAware {

    PAY("00", "平台服务费"),
    REFUND("02", "退款"),
    REPAY("03", "还款"),
    REFUND_REPAY("04", "退还款");

    private String code;
    private String msg;

    private static Map<String, ReconOrderFeeTypeEnum> map;

    ReconOrderFeeTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconOrderFeeTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconOrderFeeTypeEnum get(String code) {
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

    public static Map<String, ReconOrderFeeTypeEnum> getList() {
        return map;
    }
}
