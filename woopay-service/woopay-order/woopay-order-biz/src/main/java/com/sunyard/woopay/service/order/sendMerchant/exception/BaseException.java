package com.sunyard.woopay.service.order.sendMerchant.exception;

import com.sunyard.woopay.service.order.sendMerchant.enums.EnumAware;
import lombok.extern.slf4j.Slf4j;

/**
 * Created by Think on 2020/2/24.
 */

@Slf4j
public class BaseException extends RuntimeException {
    private String errCode = "UNKNOWN_EXCEPTION";

    public BaseException(EnumAware enumAware, Throwable e) {
        super(enumAware.getMsg(), e);
        this.errCode = enumAware.getCode();
    }

    public BaseException(EnumAware enumAware) {
        super(enumAware.getMsg());
        this.errCode = enumAware.getCode();
    }

    public BaseException(String errorCode, String errorMsg) {
        super(errorMsg);
        this.errCode = errorCode;
    }

    public BaseException(String errorCode, String errorMsg, Throwable e) {
        super(errorMsg, e);
        this.errCode = errorCode;
    }

    public String getErrCode() {
        return this.errCode;
    }

    public void setErrCode(String errCode) {
        this.errCode = errCode;
    }

    public void print() {
        log.error("======>>BaseException, 错误码:{}, 错误信息:{}", this.errCode, this.getMessage());
    }
}

