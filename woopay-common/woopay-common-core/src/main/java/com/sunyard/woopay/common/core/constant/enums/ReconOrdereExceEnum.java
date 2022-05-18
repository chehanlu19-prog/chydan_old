package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单对账异常枚举
 */
public enum ReconOrdereExceEnum implements EnumAware {

    GALLERY_NO("01", "通道单边"),
    PLAT_NO("02", "平台单边"),
    DIFF_AMT("03", "金额不一致"),
    DIFF_STATUS("04", "状态不一致"),
    GALLERY_MORE("05", "通道多单"),
    DIFF_AMT_STATUS("06", "金额和状态均不一致");

    private String code;
    private String msg;

    private static Map<String, ReconOrdereExceEnum> map;

    ReconOrdereExceEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconOrdereExceEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconOrdereExceEnum get(String code) {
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

    public static Map<String, ReconOrdereExceEnum> getList() {
        return map;
    }
}
