package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 订单查询响应参数
 * @date 2021-03-02 15:03:43
 */
@Data
@ApiModel(value = "订单查询响应业务参数")
public class OrderQueryRespDto{

	/**
	 * 请求订单号
	 */
	@ApiModelProperty(value="请求订单号")
	private String reqOrdId;

	/**
	 * 支付订单号
	 */
	@ApiModelProperty(value="支付订单号")
	private String payOrdId;

	/**
	 * 场景信息
	 */
	@ApiModelProperty(value="场景信息")
	private SceneInfoDto sceneInfo;

	/**
	 * 订单信息
	 */
	@ApiModelProperty(value="订单信息")
	private OrderInfoDto orderInfo;

	/**
	 * 付款方信息
	 */
	@ApiModelProperty(value="付款方信息")
	private PayerInfoDto payerInfo;
}
