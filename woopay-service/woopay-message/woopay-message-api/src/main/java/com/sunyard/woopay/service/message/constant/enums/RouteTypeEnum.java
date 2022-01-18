package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 路由类型枚举
 * @date 2022-01-16 10:07:09
 * @Version 1.0
 */
public enum RouteTypeEnum implements EnumAware {

	HTTP("HTTP","http/https通讯方式"),
	EMAIL("EMAIL","邮件通讯方式"),
	SMS("SMS","短信通讯方式"),
	WPA("WPA","微信公众号通讯方式"),
	WMP("WMP","微信小程序通讯方式"),
	;

	private String code;

	private String msg;

	private static Map<String, RouteTypeEnum> map;

	RouteTypeEnum(String code,String msg){
		this.code = code;
		this.msg = msg;
		put(code,this);
	}

	public static void put(String code, RouteTypeEnum routeTypeEnum){
		if(MapUtils.isEmpty(map)){
			map = new HashMap<>();
		}
		map.put(code,routeTypeEnum);
	}

	public static RouteTypeEnum get(String code){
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
