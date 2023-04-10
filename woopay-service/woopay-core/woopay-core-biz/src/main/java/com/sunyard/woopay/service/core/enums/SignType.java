package com.sunyard.woopay.service.core.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;

/**
 * @author ：li.xiang
 * @date ：Created in 2023/01/04 10:11
 * @description：调用方类型枚举
 * @version: 1.0
 */
public enum SignType implements EnumAware {

	MD5("MD5","MD5加签"),
    RSA("RSA","RSA加签");

    private String code;
    private String name;

    private SignType(String code , String name){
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
