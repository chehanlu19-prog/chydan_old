package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 资方垫资状态枚举
 */
public enum BlngSrcTpEnum implements EnumAware {

    MERCHANT("M", "商户"),
	PLATFORM("P", "平台"),
	FUNDER("F", "资方");

    private String code;
    private String msg;

    private static Map<String, BlngSrcTpEnum> map;

    BlngSrcTpEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BlngSrcTpEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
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

    public static Map<String, BlngSrcTpEnum> getList() {
        return map;
    }
}
