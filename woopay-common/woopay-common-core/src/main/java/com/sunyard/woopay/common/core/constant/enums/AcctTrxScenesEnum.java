package com.sunyard.woopay.common.core.constant.enums;

import com.alibaba.ttl.internal.javassist.runtime.Inner;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 账务交易场景类型枚举
 */
public enum AcctTrxScenesEnum implements EnumAware {

    PAY("01", "支付"),
    REFUND("02", "退款"),
    RECHARGE("03", "充值"),
    WITHDRAWAL("04", "提现"),
    SPLIT_PAY("05", "支付分账"),
    SPLIT_REFUND("06", "退款分账"),
    REPAY("07", "还款"),
    REFUND_REPAY("08", "退还款"),
    SPLIT_MKT("09", "营销分账"),
    SPLIT_MKT_REFUND("10", "营销退款分账"),
    SETTLE("11", "资金结算分账"),
    INNER_SPLIT("12", "账簿划转"),
    RECHARGEE("RECHARGE", "充值"),
    WITHDRAW("WITHDRAWAL", "提现"),
    ;

    private String code;
    private String msg;

    private static Map<String, AcctTrxScenesEnum> map;

    AcctTrxScenesEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctTrxScenesEnum acctTrxScenesEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTrxScenesEnum);
    }

    public static AcctTrxScenesEnum get(String code) {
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
