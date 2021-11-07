package com.sunyard.woopay.common.core.dto;

import com.sunyard.woopay.common.core.util.enums.EnumAware;
import lombok.Data;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/29 10:41
 * @Version : 1.0
 */
@Data
public class BaseResult {

	/**
	 * 处理结果
	 */
	private boolean result;

	/**
	 * 错误码
	 */
	private String errorCode;

	/**
	 * 错误描述
	 */
	private String errorMsg;

	public BaseResult() {

	}

	public BaseResult(boolean result) {
		this.result = result;
	}

	public BaseResult(boolean result, String errorCode, String errorMsg) {
		this.result = result;
		this.errorCode = errorCode;
		this.errorMsg = errorMsg;
	}

	public BaseResult(boolean result, EnumAware error) {
		this.result = result;
		this.errorCode = error.getCode();
		this.errorMsg = error.getMsg();
	}
}
