package com.sunyard.woopay.service.core.exception;

import com.sunyard.woopay.common.core.exception.BizException;
import com.sunyard.woopay.common.core.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Description 进件服务异常
 * @Author : hongfu
 * @Date : 2021/3/22 9:30
 * @Version : 1.0
 */
public class IntoException extends BizException {

	private static final long serialVersionUID = 1L;
	private static final Logger log = LoggerFactory.getLogger(IntoException.class);

	public static void isEmpty(String name,String value){
		if(StringUtils.isEmpty(value)){
			throw  new IntoException("A10010019", "参数"+name+"不能为空");
		}
	}

	public static void isEmpty(String explain,String name,String value){
		if(StringUtils.isEmpty(value)){
			throw  new IntoException("A10010019", "参数"+explain+"-"+name+"不能为空");
		}
	}

	public static void noLegal(String name,String value){
		throw  new IntoException("A10010020", "参数"+name+"数据格式不正确");
	}

	public static void noLegal(String explain,String name,String value){
		throw  new IntoException("A10010020", "参数"+explain+"-"+name+"数据格式不正确");

	}

	public IntoException(String code, String msgFormat, Object... args) {
		super(code, msgFormat, args);
	}

	public IntoException() {
		super();
	}

	public IntoException(String message) {
		super(message);
	}

	public IntoException(String message, Throwable cause) {
		super(message, cause);
	}

	public IntoException(Throwable cause) {
		super(cause);
	}

	@Override
	public IntoException print() {
		log.info("==>BizException, code:" + this.code + ", msg:" + this.msg);
		return this;
	}
}
