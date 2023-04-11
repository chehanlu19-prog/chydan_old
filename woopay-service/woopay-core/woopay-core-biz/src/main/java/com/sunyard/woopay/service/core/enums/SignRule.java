package com.sunyard.woopay.service.core.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;

/**
 * @author ：li.xiang
 * @date ：Created in 2023/01/04 10:11
 * @description：调用方类型枚举
 * @version: 1.0
 */
public enum SignRule implements EnumAware {

    ALL("ALL","对请求和响应参数都签名 "),
	REQUEST("REQUEST","只对请求参数签名"),
	RESPONSE("RESPONSE","只对响应参数签名");

    private String code;
    private String name;

    private SignRule(String code , String name){
        this.code = code;
        this.name = name;
    }


	@Override
	public String getCode() {
		return code;
	}

    @Override
    public String getMsg() {
        return name;
    }
}
