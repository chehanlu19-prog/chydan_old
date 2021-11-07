package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description  普通支付订单信息
 * @Author : diao.w
 * @Date : 2021/1/19 14:23
 * @Version : 1.0
 */
@Data
@ApiModel(value = "普通支付订单基本信息")
public class GeneralOrderInfoDto {

	/**
	 * 商户订单号
	 */
	@ApiModelProperty(value="商户订单号")
	private String mchOrdId;
	/**
	 * 订单标题
	 */
	@ApiModelProperty(value="订单标题")
	private String subject;
	/**
	 * 商户费项
	 */
	@ApiModelProperty(value="商户费项")
	private String mchFeeType;
	/**
	 * 商品描述信息
	 */
	@ApiModelProperty(value="商品描述信息")
	private String description;
	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal totalAmt;
	/**
	 * 收款方用户号
	 */
	@ApiModelProperty(value="收款方用户号")
	private String sellerId;
	/**
	 * 备注数据
	 */
	@ApiModelProperty(value="备注数据")
	private String remark;

}
