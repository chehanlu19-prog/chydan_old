package com.sunyard.woopay.common.security.exception;

import org.springframework.security.core.AuthenticationException;

public class ChydanLoginException extends AuthenticationException {
    public ChydanLoginException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public ChydanLoginException(String msg) {
        super(msg);
    }

}
