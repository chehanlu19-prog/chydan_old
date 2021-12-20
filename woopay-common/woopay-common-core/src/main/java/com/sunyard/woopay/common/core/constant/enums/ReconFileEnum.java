package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 对账文件类型枚举
 */
public enum ReconFileEnum implements EnumAware {

    PAY("01", "支付"),
    REFUND("02", "退款");

    private String code;
    private String msg;

    private static Map<String, ReconFileEnum> map;

    ReconFileEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconFileEnum reconFileEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, reconFileEnum);
    }

    public static ReconFileEnum get(String code) {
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

    public static Map<String, ReconFileEnum> getList() {
        return map;
    }
}
