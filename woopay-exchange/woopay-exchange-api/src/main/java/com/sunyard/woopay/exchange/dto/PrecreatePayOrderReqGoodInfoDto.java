package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zyf
 * @program: woopay
 * @description: 支付订单预创建-商品信息
 * @date 2021-11-30 17:16
 */
@Data
@ApiModel(value = "商品信息")
public class PrecreatePayOrderReqGoodInfoDto {

	/**
	 * 品牌名称
	 */
	@ApiModelProperty(value="品牌名称")
	private String mrchntName;

	/**
	 * 商品名称
	 */
	@ApiModelProperty(value="商品名称")
	private String goodName;

	/**
	 * 商品图片
	 */
	@ApiModelProperty(value="商品图片")
	private String goodImage;

	/**
	 * 商品描述
	 */
	@ApiModelProperty(value="商品描述")
	private String goodDesc;

	/**
	 * 商品价格
	 */
	@ApiModelProperty(value="商品价格")
	private BigDecimal goodPrice;




}
