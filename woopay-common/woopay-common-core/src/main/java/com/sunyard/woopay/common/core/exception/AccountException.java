package com.sunyard.woopay.common.core.exception;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description 账户服务业务异常
 * @Author : daoq.c
 * @Date : 2021/3/22 9:30
 * @Version : 1.0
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
