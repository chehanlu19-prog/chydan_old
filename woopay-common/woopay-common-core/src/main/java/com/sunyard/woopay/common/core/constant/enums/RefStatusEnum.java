package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 退款交易类型枚举
 * @author admin
 */
public enum RefStatusEnum implements EnumAware {

	INIT("I", "系统已受理"),
	WAIT("W","系统退款中"),
	REFING("R","通道退款中"),
	SUCCESS("S", "退款成功"),
	FAIL("F", "退款失败");
    private String code;
    private String msg;

    private static Map<String, RefStatusEnum> map;

    RefStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, RefStatusEnum refStatusEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, refStatusEnum);
    }

    public static RefStatusEnum get(String code) {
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
