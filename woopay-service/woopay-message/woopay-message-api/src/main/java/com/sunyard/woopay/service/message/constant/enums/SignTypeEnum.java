package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 加密类型枚举
 * @date 2022-01-16 10:01:13
 * @Version 1.0
 */
public enum SignTypeEnum implements EnumAware {

	NO_SIGN("0","无需签名"),
	MD5_NO_SIGN_KEY("1","MD5无密钥"),
	MD5_HAS_SIGN_KEY("2","MD5有密钥"),
	RSA("3","RSA签名"),
	;

	private String code;

	private String msg;

	private static Map<String, SignTypeEnum> map;

	SignTypeEnum (String code,String msg){
		this.code = code;
		this.msg = msg;
		put(code,this);
	}

	public static void put(String code, SignTypeEnum signTypeEnum){
		if(MapUtils.isEmpty(map)){
			map = new HashMap<>();
		}
		map.put(code,signTypeEnum);
	}

	public SignTypeEnum get(String code){
		return map.get(code);
	}

	@Override
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	@Override
	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}
