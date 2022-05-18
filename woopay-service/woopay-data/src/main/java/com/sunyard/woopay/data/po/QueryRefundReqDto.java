package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description:前端查询退款订单信息DTO
 * @Auther: zyf
 * @create: 2021/12/15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class QueryRefundReqDto {


	/**
	 * 订单编号
	 */
	@ApiModelProperty(value = "订单编号")
	private String refundId;
	/**
	 * 外部订单编号
	 */
	@ApiModelProperty(value = "外部订单编号")
	private String outRefundId;
	/**
	 * 交易日期范围（最小值,yyyy-MM-dd）
	 */
	@ApiModelProperty(value = "交易日期最小值")
	private String afterDate;
	/**
	 * 交易日期范围（最大值,yyyy-MM-dd）
	 */
	@ApiModelProperty(value = "交易日期最大值")
	private String beforeDate;
	/**
	 * 商户编号
	 */
	@ApiModelProperty(value = "商户编号")
	private String merchantId;
	/**
	 * 商户名称
	 */
	@ApiModelProperty(value = "商户名称")
	private String merchantName;
	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String refundStatus;
	/**
	 * 退款源订单号
	 */
	@ApiModelProperty(value="退款源订单号")
	private String refundOriOrderId;

	/**
	 * 门店编号
	 */
	@ApiModelProperty(value="门店编号")
	private String storeId;

	/**
	 * 门店名称
	 */
	@ApiModelProperty(value="门店名称")
	private String storeName;

	/**
	 * 客户编号
	 */
	@ApiModelProperty(value="客户编号")
	private String customerId;
}
