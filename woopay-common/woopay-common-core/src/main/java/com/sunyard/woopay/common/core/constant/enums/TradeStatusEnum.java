package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 交易状态枚举
 */
public enum TradeStatusEnum implements EnumAware {

    INIT("I", "待支付"),
	WAIT("W","支付中"),
    SUCCESS("S", "成功"),
    FAIL("F", "失败"),
	PART_REF("P","部分退款"),
	FULL_REF("D", "全额退款"),
    CLOSE("C", "关闭");

    private String code;
    private String msg;

    private static Map<String, TradeStatusEnum> map;

    TradeStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, TradeStatusEnum tradeStatusEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, tradeStatusEnum);
    }

    public static TradeStatusEnum get(String code) {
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
