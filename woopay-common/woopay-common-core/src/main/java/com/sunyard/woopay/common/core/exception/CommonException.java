package com.sunyard.woopay.common.core.exception;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @author Thud
 * @date 2019/12/19 11:00
 */
public class CommonException extends BaseException {
	public CommonException(EnumAware enumAware, Throwable e) {
		super(enumAware, e);
	}

	public CommonException(EnumAware enumAware) {
		super(enumAware);
	}

	public CommonException(String errorCode, String errorMsg) {
		super(errorCode, errorMsg);
	}

	public CommonException(String errorCode, String errorMsg, Throwable e) {
		super(errorCode, errorMsg, e);
	}
}
