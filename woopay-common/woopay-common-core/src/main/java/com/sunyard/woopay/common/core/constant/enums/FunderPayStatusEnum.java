package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 资方垫资状态枚举
 */
public enum FunderPayStatusEnum implements EnumAware {

	NO_FUNDER_PAY("0", "不涉及"),
    WAIT_FUNDER_PAY("1", "待垫资"),
	FUNDER_PAYING("2", "垫资中"),
	FUNDER_PAY_SUCCESS("3", "已垫资"),
	FUNDER_PAY_FAILD("4", "垫资失败"),
    ACCT_SUCCESS("5", "已记账"),
    NOTIFY_SUCCESS("6", "已通知信贷"),
	NOTIFY_FAILD("7", "通知信贷失败");

    private String code;
    private String msg;

    private static Map<String, FunderPayStatusEnum> map;

    FunderPayStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, FunderPayStatusEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static FunderPayStatusEnum get(String code) {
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

    public static Map<String, FunderPayStatusEnum> getList() {
        return map;
    }
}
