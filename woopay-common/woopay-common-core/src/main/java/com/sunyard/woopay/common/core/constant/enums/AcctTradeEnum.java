package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 账务类型枚举
 */
public enum AcctTradeEnum implements EnumAware {

    PAY("01", "支付"),
    REFUND("02", "退款"),
    SPLIT("03", "分账"),
    WITHDRAWAL("04", "提现"),
    RECHARGE("05", "充值"),
    REPAY("06", "还款"),
    REPAY_REFUND("07", "还款退款");

    private String code;
    private String msg;

    private static Map<String, AcctTradeEnum> map;

    AcctTradeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctTradeEnum acctDrctnEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctDrctnEnum);
    }

    public static AcctTradeEnum get(String code) {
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
}
