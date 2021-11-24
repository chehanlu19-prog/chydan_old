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
	private String result;

	/**
	 * 结果描述
	 */
	private String resultMsg;

	public String isResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public String getResultMsg() {
		return resultMsg;
	}

	public void setResultMsg(String resultMsg) {
		this.resultMsg = resultMsg;
	}

	public ApiRespContentDto(String result, String resultMsg) {
		this.result = result;
		this.resultMsg = resultMsg;
	}

	public ApiRespContentDto() {
	}

}
