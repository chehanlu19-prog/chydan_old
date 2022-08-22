package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 通道订单创建
 * @Author : zyf
 * @Date : 2021/11/26 16:27
 * @Version : 1.0
 */
@Data
@ApiModel(value = "通道订单创建响应业务参数")
public class OrderPayRespDto {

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
	/**
	 * 支付指令串
	 */
	@ApiModelProperty(value="支付指令串")
	private String prepayId;
	/**
	 * 返回地址
	 */
	@ApiModelProperty(value="返回地址")
	private String returnUrl;
	/**
	 * 中断地址
	 */
	@ApiModelProperty(value="中断地址")
	private String quitUrl;



}
