package com.sunyard.woopay.common.core.util.enums;

/**
 * @Description 未知异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum SystemError implements EnumAware {

    UNKNOWN_ERROR("UNKNOWN_ERROR", "未知异常"),;
    private String code;
    private String msg;

    SystemError(String code, String name) {
        this.code = code;
        this.msg = name;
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
