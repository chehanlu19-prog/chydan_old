package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 对账状态请枚举
 */
public enum ReconStatusEnum implements EnumAware {

	WAIT("00", "待对账"),
	EXECING("01", "对账中"),
    SUCCESS("02", "对账成功"),
	FAILD("03", "对账失败"),
    SETTLE("04", "结算中");

    private String code;
    private String msg;

    private static Map<String, ReconStatusEnum> map;

    ReconStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, ReconStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static ReconStatusEnum get(String code) {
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

    public static Map<String, ReconStatusEnum> getList() {
        return map;
    }
}
