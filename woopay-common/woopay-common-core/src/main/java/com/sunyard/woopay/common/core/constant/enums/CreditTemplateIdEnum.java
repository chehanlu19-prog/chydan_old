package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 还款状态枚举
 */
public enum CreditTemplateIdEnum implements EnumAware {

    PENGING_REPAY("CJVre4xqDhCpHJUDVcQa9PFj-xnoLI0kXReCcAXmo9o", "待付款提醒"),
    OVERDUE_WARN("H_kIoGFsctBOu7YqaCMRtPKAGrrte_mXsOPLKzNi3fw", "逾期预警"),
	OVERDUE_NOTIFY("o6joy1yOxLmQOOKUWIwv8XoB5uddd6yWOn6HoG2roq8", "逾期通知");

    private String code;
    private String msg;

    private static Map<String, CreditTemplateIdEnum> map;

    CreditTemplateIdEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CreditTemplateIdEnum openAcctProcessEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, openAcctProcessEnum);
    }

    public static CreditTemplateIdEnum get(String code) {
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

    public static Map<String, CreditTemplateIdEnum> getList() {
        return map;
    }
}
