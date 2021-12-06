package com.sunyard.woopay.api.enums;

import com.sunyard.woopay.api.util.MapUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 所属源类型
 */
public enum BlngSrcTpEnum implements EnumAware {

    MERCHANT("M", "商户"),
	PLATFORM("P", "平台"),
	MONEY_SIDE("F", "资金方");

    private String code;
    private String msg;

    private static Map<String, BlngSrcTpEnum> map;

    BlngSrcTpEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BlngSrcTpEnum acctTypeEnum) {
        if (MapUtil.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
    }

    public static BlngSrcTpEnum get(String code) {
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
