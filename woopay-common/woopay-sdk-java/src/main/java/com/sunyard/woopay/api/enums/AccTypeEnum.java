package com.sunyard.woopay.api.enums;

import com.sunyard.woopay.api.util.MapUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 账簿类型
 */
public enum AccTypeEnum implements EnumAware {

	PAYMENT_ACCOUNT("01", "收款账户"),
	MARKETING_ACCOUNT("03", "营销账户"),
	CAPITAL_ACCOUNT("04", "资金账户"),
	PLATFORM_SERVICE_ACCOUN("05", "平台服务费账户"),
	OTHER("09", "其他");

    private String code;
    private String msg;

    private static Map<String, AccTypeEnum> map;

    AccTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AccTypeEnum acctTypeEnum) {
        if (MapUtil.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
    }

    public static AccTypeEnum get(String code) {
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
