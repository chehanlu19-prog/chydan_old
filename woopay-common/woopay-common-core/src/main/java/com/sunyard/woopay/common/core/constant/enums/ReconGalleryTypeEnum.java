package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付状态请枚举
 */
public enum ReconGalleryTypeEnum implements EnumAware {

    CICCPAY("10", "中金通道"),
    ALLIPAY("20", "支付宝"),
    WEPAY("30", "微信");

    private String code;
    private String msg;

    private static Map<String, ReconGalleryTypeEnum> map;

    ReconGalleryTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconGalleryTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconGalleryTypeEnum get(String code) {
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

    public static Map<String, ReconGalleryTypeEnum> getList() {
        return map;
    }
}
