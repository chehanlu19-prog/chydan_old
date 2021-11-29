package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author zyf
 * @program: woopay
 * @description: 支付订单预创建-订单信息
 * @date 2021-11-22 11:09:01
 */
@Data
@ApiModel(value = "订单信息")
public class QueryPayOrderRespOrderInfoDto {

	/**
	 * 订单标题
	 */
	@ApiModelProperty(value="订单标题")
	private String subject;

	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal sumAmt;

	/**
	 * 订单应付金额
	 */
	@ApiModelProperty(value="订单应付金额")
	private BigDecimal orderPayAmt;

	/**
	 * 商户编号
	 */
	@ApiModelProperty(value="商户编号")
	private String merchantId;

	/**
	 * 商户名称
	 */
	@ApiModelProperty(value="商户名称")
	private String merchantName;

	/**
	 * 商品描述
	 */
	@ApiModelProperty(value="商品描述")
	private Object description;

	/**
	 * 商品描述
	 */
	@ApiModelProperty(value="商户备用字段")
	private Object merchantRemark;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String orderStatus;

	/**
	 * 订单创建时间
	 */
	@ApiModelProperty(value="订单创建时间")
	private LocalDateTime createdTime;


}
