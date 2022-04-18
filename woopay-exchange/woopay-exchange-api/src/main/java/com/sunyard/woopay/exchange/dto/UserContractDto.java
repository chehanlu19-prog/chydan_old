package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * @Description 分期合同响应体
 * @Author : taoye
 * @Date : 2022/04/1 2:18
 * @Version : 1.0
 */
@Data
@ApiModel(value = "分期合同响应体")
public class UserContractDto {

	/**
	 * 合同ID
	 */
	@ApiModelProperty(value = "合同ID")
	private String contractId;

	/**
	 * 合同名称
	 */
	@ApiModelProperty(value = "合同名称")
	private String contractName;

	/**
	 * 分期合同创建时间
	 */
	@ApiModelProperty(value = "分期合同创建时间")
	private String createTime;
}
