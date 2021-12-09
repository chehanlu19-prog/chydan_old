package com.sunyard.woopay.common.core.exception;

import com.sunyard.woopay.common.core.util.enums.EnumAware;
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

    /**
     * 描述信息中包含占位符
     *
     * @param enumAware
     * @param value
     */
    public BaseException(EnumAware enumAware, String... value) {
        super(String.format(enumAware.getMsg(), value));
        this.errCode = enumAware.getCode();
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

