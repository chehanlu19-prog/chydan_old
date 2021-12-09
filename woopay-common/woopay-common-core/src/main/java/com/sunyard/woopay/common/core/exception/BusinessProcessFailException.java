package com.sunyard.woopay.common.core.exception;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @author xin.zh
 * @program: woopay
 * @description: 业务处理失败
 * @date 2021-04-15 15:30:26
 * @Version 1.0
 */
public class BusinessProcessFailException extends BaseException {
    public BusinessProcessFailException(EnumAware enumAware, Throwable e) {
        super(enumAware, e);
    }

    public BusinessProcessFailException(EnumAware enumAware) {
        super(enumAware);
    }

    public BusinessProcessFailException(String errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }

    public BusinessProcessFailException(String errorCode, String errorMsg, Throwable e) {
        super(errorCode, errorMsg, e);
    }

    public BusinessProcessFailException(EnumAware enumAware, String... value) {
        super(enumAware, value);
    }
}
