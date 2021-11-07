package com.sunyard.woopay.common.core.exception;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @author wd
 * @program: woopay
 * @description: 参数校验不存在异常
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
}
