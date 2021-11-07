package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 对账状态枚举
 */
public enum BoaStatusEnum implements EnumAware {

	INIT("0", "初始状态"),
	SUCCESS("1","匹配成功"),
	AMTDIFF("2", "资金不一致"),
	STATUSDIFF("3", "交易状态不一致"),
	UNILATERAL("4", "单边账单");

    private String code;
    private String msg;

    private static Map<String, BoaStatusEnum> map;

    BoaStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BoaStatusEnum tradeStatusEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, tradeStatusEnum);
    }

    public static BoaStatusEnum get(String code) {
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
