package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 订单调整
 * @Author : zyf
 * @Date : 2021/11/26 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单调整请求业务参数")
public class OrderAdjustRespDto {

	/**
	 * 处理结果
	 */
	@ApiModelProperty(value="处理结果")
	private String result;

	/**
	 * 结果描述
	 */
	@ApiModelProperty(value="结果描述")
	private String resultMsg;

	@ApiModelProperty(value="结果描述")
	private List<OrderAdjustDto> adjustList;

}
