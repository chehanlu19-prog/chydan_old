package com.sunyard.woopay.common.core.dto;

import lombok.Data;

/**
 * @Description 统一应答业务数据基类
 * @Author : diao.w
 * @Date : 2021/1/19 11:11
 * @Version : 1.0
 */
@Data
public class ApiRespContentDto {

	/**
	 * 业务结果
	 */
	private boolean result;

	/**
	 * 结果描述
	 */
	private String resultMsg;

	public boolean isResult() {
		return result;
	}

	public void setResult(boolean result) {
		this.result = result;
	}

	public String getResultMsg() {
		return resultMsg;
	}

	public void setResultMsg(String resultMsg) {
		this.resultMsg = resultMsg;
	}

	public ApiRespContentDto(boolean result, String resultMsg) {
		this.result = result;
		this.resultMsg = resultMsg;
	}

	public ApiRespContentDto() {
	}

}
