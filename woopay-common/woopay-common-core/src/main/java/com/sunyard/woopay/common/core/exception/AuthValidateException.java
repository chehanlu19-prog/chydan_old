package com.sunyard.woopay.common.core.exception;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description 授权权限不足
 * @Author : daoq.c
 * @Date : 2021/3/22 9:30
 * @Version : 1.0
 */
public class AuthValidateException extends BaseException {

    public AuthValidateException(EnumAware enumAware, Throwable e) {
        super(enumAware, e);
    }

    public AuthValidateException(EnumAware enumAware) {
        super(enumAware);
    }

    public AuthValidateException(String errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }

    public AuthValidateException(String errorCode, String errorMsg, Throwable e) {
        super(errorCode, errorMsg, e);
    }

    public AuthValidateException(EnumAware enumAware, String... value) {
        super(enumAware, value);
    }
}
