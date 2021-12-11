package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 分账状态枚举
 */
public enum SplitStatusEnum implements EnumAware {

    WAIT_SPLIT("1", "待分账"),
    SPLITING("2", "分账中"),
	SPLIT_SUCCESS("3", "已分账"),
	SPLIT_FAILD("4", "分账失败"),
    ACCT_SUCCESS("5", "已记账");

    private String code;
    private String msg;

    private static Map<String, SplitStatusEnum> map;

    SplitStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, SplitStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static SplitStatusEnum get(String code) {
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

    public static Map<String, SplitStatusEnum> getList() {
        return map;
    }
}
