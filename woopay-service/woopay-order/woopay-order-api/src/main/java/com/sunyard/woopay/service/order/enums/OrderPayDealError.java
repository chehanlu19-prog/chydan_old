package com.sunyard.woopay.service.order.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description api校验异常
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum OrderPayDealError implements EnumAware {

	//业务异常
	ORDER_DEAL_ERROR("ORDER_SERVICE_40001001", "功能流程标志不存在！"),



	;
	private String code;
	private String msg;

	OrderPayDealError(String code, String name) {
		this.code = code;
		this.msg = name;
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
