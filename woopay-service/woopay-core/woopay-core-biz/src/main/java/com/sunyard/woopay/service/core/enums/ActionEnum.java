package com.sunyard.woopay.service.core.enums;

/**
 * @author ：hwx
 * @date ：Created in 2023/2/6 15:15
 * @description：
 * @modified By：
 * @version:
 */
public enum ActionEnum {

    /**
     *
     */
    RECHARGE("0", "充值"),
    WITHDRAW("1", "提现"),
    TRANS("2", "划转"),
    ;

    private String code;

    private String value;

    ActionEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public static String getValue(String code) {
        ActionEnum[] values = values();
            for (ActionEnum value : values) {
                if (value.code.equals(code)) {
                    return value.value;
                }
        }
        return "";
    }

}
