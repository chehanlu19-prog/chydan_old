package com.sunyard.woopay.api.enums;

import com.sunyard.woopay.api.util.MapUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 业务场景
 */
public enum BizChannelEnum implements EnumAware {

    MCH_APP("00", "商户APP"),
    MCH_MINI_APPS("01", "商户小程序"),
    PLAT_MINI_APPS("02", "平台小程序"),
	WOOPAY_MINI_APPS("03", "woopay小程序");

    private String code;
    private String msg;

    private static Map<String, BizChannelEnum> map;

    BizChannelEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BizChannelEnum acctTypeEnum) {
        if (MapUtil.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
    }

    public static BizChannelEnum get(String code) {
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
