package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description:前端查询退款订单信息DTO
 * @Auther: zyf
 * @create: 2021/12/15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class QueryOrderLogRefundReqDto {


	/**
	 * 订单编号
	 */
	@ApiModelProperty(value = "订单编号")
	private String refundId;
	/**
	 * 父订单编号
	 */
	@ApiModelProperty(value="父订单编号")
	private String prntRefundId;
	/**
	 * 外部订单编号
	 */
	@ApiModelProperty(value = "外部订单编号")
	private String outRefundId;
	/**
	 * 交易时间（yyyy-MM-dd HH:mm:ss）
	 */
	@ApiModelProperty(value = "交易时间")
	private List<String> reqTime;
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
