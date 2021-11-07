package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 业务系统类型枚举
 */
public enum BizSysTypeEnum implements EnumAware {

    Ecommerce("A", "电商平台"),
    SupplyChain("B", "供应链平台"),
    DirectLink("C", "直连平台"),
	;

    private String code;
    private String msg;

    private static Map<String, BizSysTypeEnum> map;

    BizSysTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BizSysTypeEnum bizSysTypeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, bizSysTypeEnum);
    }

    public static BizSysTypeEnum get(String code) {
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
