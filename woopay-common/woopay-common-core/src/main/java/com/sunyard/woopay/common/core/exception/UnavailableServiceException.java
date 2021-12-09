package com.sunyard.woopay.common.core.exception;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @author xin.zh
 * @program: woopay
 * @description: 服务不可用
 * @date 2021-04-15 15:30:26
 * @Version 1.0
 */
public class UnavailableServiceException extends BaseException {
    public UnavailableServiceException(EnumAware enumAware, Throwable e) {
        super(enumAware, e);
    }

    public UnavailableServiceException(EnumAware enumAware) {
        super(enumAware);
    }

    public UnavailableServiceException(String errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }

    public UnavailableServiceException(String errorCode, String errorMsg, Throwable e) {
        super(errorCode, errorMsg, e);
    }

    public UnavailableServiceException(EnumAware enumAware, String... value) {
		super(enumAware, value);
    }
}
