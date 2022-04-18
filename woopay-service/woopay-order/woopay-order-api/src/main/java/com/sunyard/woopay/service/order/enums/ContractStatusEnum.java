package com.sunyard.woopay.service.order.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;

/**
 * @Description 合同状态枚举值
 * @Author taoye
 * @Date 2022/4/2 13:40
 * @Version 1.0
 */
public enum ContractStatusEnum implements EnumAware {
	BEFORE_DOWNLOAD_CONTRACT("01","签署中"),
	DOWNLOADED_CONTRACT("02","已完成"),
	FAIL_DOWNLOADED_CONTRACT("03","签署失败"),;

	private String code;
	private String msg;

	ContractStatusEnum(String code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return msg;
	}
}
