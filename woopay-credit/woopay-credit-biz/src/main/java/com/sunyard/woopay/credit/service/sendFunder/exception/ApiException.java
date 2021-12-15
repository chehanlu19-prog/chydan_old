package com.sunyard.woopay.credit.service.sendFunder.exception;


import com.sunyard.woopay.credit.service.sendFunder.enums.EnumAware;

/**
 * @author Thud
 * @date 2019/12/19 11:00
 */
public class ApiException extends BaseException {
    public ApiException(EnumAware enumAware, Throwable e) {
        super(enumAware, e);
    }

    public ApiException(EnumAware enumAware) {
        super(enumAware);
    }

    public ApiException(String errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }

    public ApiException(String errorCode, String errorMsg, Throwable e) {
        super(errorCode, errorMsg, e);
    }
}
