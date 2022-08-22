package com.sunyard.woopay.service.recon.exception;

import com.sunyard.woopay.common.core.exception.BaseException;
import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * 对账异常类
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
public class BoaException extends BaseException {
    public BoaException(EnumAware enumAware, Throwable e) {
        super(enumAware, e);
    }

    public BoaException(EnumAware enumAware) {
        super(enumAware);
    }

    public BoaException(String errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }

    public BoaException(String errorCode, String errorMsg, Throwable e) {
        super(errorCode, errorMsg, e);
    }
}
