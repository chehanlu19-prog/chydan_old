package com.sunyard.woopay.common.core.exception;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Description 异常定义基类
 * @Author zhangxin
 * @Date 2018/7/3 10:32
 * @Version 1.0
 */
public class NewBizException extends RuntimeException {

    private static final long serialVersionUID = -5875371379845226068L;

    private static final Logger log = LoggerFactory.getLogger(NewBizException.class);

    protected String msg;
    protected String code;

    public String getMsg() {
        return msg;
    }

    public String getCode() {
        return code;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public NewBizException(String code, String msgFormat, Object... args){
        super(String.format(msgFormat,args));
        this.code = code;
        this.msg = String.format(msgFormat,args);
    }

    public NewBizException newInstance(String msgFormate, Object... args){
        return new NewBizException(this.code,msgFormate,args);
    }

    public NewBizException() {
        super();
    }

    public NewBizException(String message) {
        super(message);
    }

    public NewBizException(String message, Throwable cause) {
        super(message, cause);
    }

    public NewBizException(Throwable cause) {
        super(cause);
    }

    public NewBizException print() {
        log.error("==>BizException, code:" + this.code + ", msg:" + this.msg);
        return this;
    }
}
