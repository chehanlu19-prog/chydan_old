package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:
 * @author: hwx
 * @create: 2022/2/16-02-16 09:48:23
 * @version: 1.0.0
 */
@Data
@ApiModel(value = "营销调整请求业务参数")
public class MkAdjustRespDto {

//	/**
//	 * 处理结果
//	 */
//	@ApiModelProperty(value="处理结果")
//	private String result;



	@ApiModelProperty(value="结果描述")
	private List<MkadjustDto> adjustList;

	/**
	 * 处理结果
	 */
	@ApiModelProperty(value="处理结果")
	private String result;

	/**
	 * 处理结果
	 */
	@ApiModelProperty(value="处理结果描述")
	private String resultMsg;

}
