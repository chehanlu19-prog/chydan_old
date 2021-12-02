package com.sunyard.woopay.service.account.exception;

import com.sunyard.woopay.common.core.exception.BaseException;
import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * 账户异常类
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
public class AccountException extends BaseException {
    public AccountException(EnumAware enumAware, Throwable e) {
        super(enumAware, e);
    }

    public AccountException(EnumAware enumAware) {
        super(enumAware);
    }

    public AccountException(String errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }

    public AccountException(String errorCode, String errorMsg, Throwable e) {
        super(errorCode, errorMsg, e);
    }
}
