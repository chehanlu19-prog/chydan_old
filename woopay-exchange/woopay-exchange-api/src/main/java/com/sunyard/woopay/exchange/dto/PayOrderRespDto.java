package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/19 15:58
 * @Version : 1.0
 */
@Data
@ApiModel(value = "下单应答业务参数")
public class PayOrderRespDto {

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
	 * 收银台链接
	 */
	@ApiModelProperty(value="收银台链接")
	private String cashierUrl;



}
