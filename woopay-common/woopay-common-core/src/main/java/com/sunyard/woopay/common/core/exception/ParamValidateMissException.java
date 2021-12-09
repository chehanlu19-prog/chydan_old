package com.sunyard.woopay.common.core.exception;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @author xin.zh
 * @program: woopay
 * @description: 缺少必输参数
 * @date 2021-04-15 15:30:26
 * @Version 1.0
 */
public class ParamValidateMissException extends BaseException {
    public ParamValidateMissException(EnumAware enumAware, Throwable e) {
        super(enumAware, e);
    }

    public ParamValidateMissException(EnumAware enumAware) {
        super(enumAware);
    }

    public ParamValidateMissException(String errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }

    public ParamValidateMissException(String errorCode, String errorMsg, Throwable e) {
        super(errorCode, errorMsg, e);
    }

    public ParamValidateMissException(EnumAware enumAware, String... value) {
        super(enumAware, value);
    }
}
