package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付状态请枚举
 */
public enum ReconProgressEnum implements EnumAware {

    GALLERY_DOWNLOAD("20", "通道对账单下载"),
    GALLERY_PARSE("21", "通道对账单解析入库"),
    GALLERY_COMP("22", "数据比对"),
    ORDER_COMP("30", "订单比对");

    private String code;
    private String msg;

    private static Map<String, ReconProgressEnum> map;

    ReconProgressEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconProgressEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconProgressEnum get(String code) {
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

    public static Map<String, ReconProgressEnum> getList() {
        return map;
    }
}
