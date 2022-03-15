package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单类型枚举
 */
public enum ReconOrderTypeEnum implements EnumAware {

    PAY("01", "支付"),
    REFUND("02", "退款"),
    REPAY("03", "还款"),
    REFUND_REPAY("04", "退还款");

    private String code;
    private String msg;

    private static Map<String, ReconOrderTypeEnum> map;

    ReconOrderTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconOrderTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconOrderTypeEnum get(String code) {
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

    public static Map<String, ReconOrderTypeEnum> getList() {
        return map;
    }
}
