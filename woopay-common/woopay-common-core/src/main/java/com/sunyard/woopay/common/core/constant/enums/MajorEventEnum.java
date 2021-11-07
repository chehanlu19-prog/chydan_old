package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 重要事件名称枚举
 */
public enum MajorEventEnum implements EnumAware {

    TRADE_STATISTICS("TRADE_STATISTICS", "交易统计任务"),
	WITHDRAWAL_STATISTICS("WITHDRAWAL_STATISTICS", "二级商户提现统计任务"),
    CHEAK_ACCT("CHEAK_ACCT", "对账任务"),


	;

    private String code;
    private String msg;

    private static Map<String, MajorEventEnum> map;

    MajorEventEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, MajorEventEnum majorEventEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, majorEventEnum);
    }

    public static MajorEventEnum get(String code) {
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
