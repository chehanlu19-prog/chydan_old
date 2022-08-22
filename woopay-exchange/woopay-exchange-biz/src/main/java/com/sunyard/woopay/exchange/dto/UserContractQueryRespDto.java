package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class UserContractQueryRespDto {

	/**
	 * 处理结果
	 */
	@ApiModelProperty(value = "处理结果")
	private String result;

	/**
	 * 结果描述
	 */
	@ApiModelProperty(value = "结果描述")
	private String resultMsg;

	/**
	 * 分期合同列表
	 */
	@ApiModelProperty(value = "分期合同列表")
	private List<UserContractDto> contractList;
}
