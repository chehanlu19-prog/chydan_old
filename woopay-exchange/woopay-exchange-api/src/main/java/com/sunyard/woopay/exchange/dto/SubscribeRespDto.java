package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 订阅通知
 * @Author : ali.lv
 * @Date : 2022/01/10 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订阅通知请求业务参数")
public class SubscribeRespDto {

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


}
