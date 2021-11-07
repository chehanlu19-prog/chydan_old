package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 子单信息
 * @Author : diao.w
 * @Date : 2021/1/19 15:46
 * @Version : 1.0
 */
@Data
@ApiModel(value = "合单支付商户订单信息数组")
public class SubOrderInfoDto {

	/**
	 * 收款方用户号
	 */
	@ApiModelProperty(value="收款方用户号")
	private String sellerId;
	/**
	 * 子单请求单号
	 */
	@ApiModelProperty(value="子单请求单号")
	private String mchOrdId;
	/**
	 * 子单金额
	 */
	@ApiModelProperty(value="子单金额")
	private BigDecimal ordAmt;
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
	 * 备注数据
	 */
	@ApiModelProperty(value="备注数据")
	private String remark;
}
