package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 加密规则枚举 0-请求参数和响应参数都不签名 1-对请求和响应参数都签名 2-只对请求参数签名  3-只对响应参数签名
 * @date 2022-01-16 10:01:13
 * @Version 1.0
 */
public enum SignRuleEnum implements EnumAware {

	NO_SIGN("0","请求参数和响应参数都不签名"),
	SIGN_REQ_AND_RESP("1","对请求和响应参数都签名"),
	SIGN_REQ("2","只对请求参数签名"),
	SIGN_RESP("3","只对响应参数签名"),

	;

	private String code;

	private String msg;

	private static Map<String, SignRuleEnum> map;

	SignRuleEnum(String code, String msg){
		this.code = code;
		this.msg = msg;
		put(code,this);
	}

	public static void put(String code, SignRuleEnum signRuleEnum){
		if(MapUtils.isEmpty(map)){
			map = new HashMap<>();
		}
		map.put(code,signRuleEnum);
	}

	public static SignRuleEnum get(String code){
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
