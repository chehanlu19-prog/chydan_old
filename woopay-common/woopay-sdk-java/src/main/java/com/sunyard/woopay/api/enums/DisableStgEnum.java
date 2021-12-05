package com.sunyard.woopay.api.enums;

import com.sunyard.woopay.api.util.MapUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 禁用分期标识
 */
public enum DisableStgEnum implements EnumAware {

	NON_PROHIBITED_STAGING("0", "非禁用分期商品"),
	PROHIBITED_STAGING("1", "禁用分期商品");

    private String code;
    private String msg;

    private static Map<String, DisableStgEnum> map;

    DisableStgEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, DisableStgEnum acctTypeEnum) {
        if (MapUtil.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
    }

    public static DisableStgEnum get(String code) {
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
