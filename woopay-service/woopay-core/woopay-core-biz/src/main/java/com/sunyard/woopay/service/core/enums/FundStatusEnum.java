package com.sunyard.woopay.service.core.enums;

/**
 * @author ：hwx
 * @date ：Created in 2023/2/6 15:15
 * @description：
 * @modified By：
 * @version:
 */
public enum FundStatusEnum {

    /**
     * 0-已下单 1-通道处理中 2-通道处理完成 3-账户处理中 4-已完成 5-已关闭 6-已失败
     */
    A("0", "已下单"),
    B("1", "通道处理中"),
    C("2", "通道处理完成"),
    D("3", "账户处理中"),
    E("4", "已完成"),
    F("5", "已关闭"),
    G("6", "已失败"),
    ;

    private String code;

    private String value;

    FundStatusEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public static String getValue(String code) {
        FundStatusEnum[] values = values();
            for (FundStatusEnum value : values) {
                if (value.code.equals(code)) {
                    return value.value;
                }
        }
        return "";
    }

}
