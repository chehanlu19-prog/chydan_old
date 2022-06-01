package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;
import java.util.HashMap;
import java.util.Map;

/**
 * 业务场景
 */
public enum BizScenesEnum implements EnumAware {

    All("10","默认(全部)"),
    ONLINE("00", "线上支付"),
    PASSIVE_SCAN("01", "客户被扫支付"),
    INITIATIVE_SCAN_DYNAMIC("02", "客户主扫-动态码"),
    INITIATIVE_SCAN_STATIC("03", "客户主扫-静态码");

    private String code;
    private String msg;

    private static Map<String, BizScenesEnum> map;

    BizScenesEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, BizScenesEnum acctTypeEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTypeEnum);
    }

    public static BizScenesEnum get(String code) {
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
