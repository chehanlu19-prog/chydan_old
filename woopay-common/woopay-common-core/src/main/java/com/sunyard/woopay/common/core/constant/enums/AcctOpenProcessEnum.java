package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 开户申请枚举
 */
public enum AcctOpenProcessEnum implements EnumAware {

    IMAGE_COLLECT("01", "影印件采集"),
    BIND_CARD("02", "绑卡申请"),
    BIND_CARD_CONFIRM("03", "绑卡确认申请"),
    OPEN_APPLY("04", "开户申请"),
    SIGN_APPLY("05", "签约申请"),
    INTO_PIECE_APPLY("06", "进件申请"),
    RETRY_IMAGE_COLLECT("07", "补发影印件");

    private String code;
    private String msg;

    private static Map<String, AcctOpenProcessEnum> map;

    AcctOpenProcessEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, AcctOpenProcessEnum acctOpenProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctOpenProcessEnum);
    }

    public static AcctOpenProcessEnum get(String code) {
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

    public static Map<String, AcctOpenProcessEnum> getList() {
        return map;
    }
}
