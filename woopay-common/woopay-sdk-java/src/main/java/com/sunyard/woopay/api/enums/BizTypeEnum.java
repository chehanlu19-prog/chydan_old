package com.sunyard.woopay.api.enums;

import com.sunyard.woopay.api.util.MapUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付类型
 */
public enum BizTypeEnum implements EnumAware {

    FULL_PAYMENT("00", "全额支付"),
	INSTALLMENT_PAYMENT("01", "分期支付");

    private String code;
    private String msg;

    private static Map<String, BizTypeEnum> map;

    BizTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BizTypeEnum acctTypeEnum) {
        if (MapUtil.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
    }

    public static BizTypeEnum get(String code) {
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
