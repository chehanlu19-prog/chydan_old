package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 分账类型枚举
 */
public enum SplitTypeEnum implements EnumAware {

	PLATFORM("00", "平台服务器"),
    MCH_REFUND_COVER("01", "商户退款备付金"),
	FUN_LEND("02", "资方放款"),
	MARK_LEND("03", "营销放款"),
    REFUND_MCH("04", "退商户"),
	REFUND_FUN("05", "退资方"),
	REFUND_MARK("06", "退营销");

    private String code;
    private String msg;

    private static Map<String, SplitTypeEnum> map;

    SplitTypeEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, SplitTypeEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static SplitTypeEnum get(String code) {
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

    public static Map<String, SplitTypeEnum> getList() {
        return map;
    }
}
