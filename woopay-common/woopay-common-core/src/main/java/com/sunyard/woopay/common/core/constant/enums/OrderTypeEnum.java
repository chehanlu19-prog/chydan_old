package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付状态请枚举
 */
public enum OrderTypeEnum implements EnumAware {

    PAY("00", "支付"),
    REFUND("01", "退支付"),
    RECHARGE("02", "充值"),
	WITHDRAM("03", "提现"),
    SPLIT("04", "分账"),
    LOAN("05", "放款"),
    REPAY("06", "还款"),
	REFUND_REPAY("07", "退还款");

    private String code;
    private String msg;

    private static Map<String, OrderTypeEnum> map;

    OrderTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, OrderTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static OrderTypeEnum get(String code) {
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

    public static Map<String, OrderTypeEnum> getList() {
        return map;
    }
}
