package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @description: 退款订单查询
 * @author: ali.lv
 * @create: 2021/12/4 9:59 上午
 **/
@Data
@ApiModel
public class OrderRefundQueryRespDto {

	@ApiModelProperty("外部退款订单号")
	private String outRefundId;

	@ApiModelProperty("退款订单号")
	private String refundId;

	@ApiModelProperty(value="来源")
	private String source;

	@ApiModelProperty(value="操作者编号")
	private String operatorId;

	@ApiModelProperty(value="操作者名称")
	private String operatorName;

	@ApiModelProperty(value="退款原因")
	private String reason;

	@ApiModelProperty(value="创建时间")
	private String createdTime;

	@ApiModelProperty(value="订单总金额")
	private BigDecimal orderSumAmt;

	@ApiModelProperty(value="订单应退金额")
	private BigDecimal orderShRefundAmt;

	@ApiModelProperty(value="商家应退金额")
	private BigDecimal mchRefundAmt;

	@ApiModelProperty(value="订单状态")
	private String refundStatus;

	@ApiModelProperty(value="退款完成时间")
	private String refundTime;

	@ApiModelProperty(value="退款明细")
	private List<RefundDetail> rfndDetailList;

	@Data
	public static class RefundDetail{

		@ApiModelProperty(value="订单编号")
		private String subRefundId;

		@ApiModelProperty(value="外部订单编号")
		private String outRefundId;

		@ApiModelProperty(value="退款类型")
		private String refundType;

		@ApiModelProperty(value="请求时间")
		private String reqTime;

		@ApiModelProperty(value="操作者编号")
		private String operatorId;

		@ApiModelProperty(value="操作者名称")
		private String operatorName;

		@ApiModelProperty(value="来源")
		private String source;

		@ApiModelProperty(value="通知地址")
		private String notifyUrl;

		@ApiModelProperty(value="商户编号")
		private String merchantId;

		@ApiModelProperty(value="商户名称")
		private String merchantName;

		@ApiModelProperty(value="客户编号")
		private String customerId;

		@ApiModelProperty(value="客户名称")
		private String customerName;

		@ApiModelProperty(value="资金方编号")
		private String funderId;

		@ApiModelProperty(value="资金方名称")
		private String funderName;

		@ApiModelProperty(value="支付通道编号")
		private String galleryId;

		@ApiModelProperty(value="币种")
		private String currency;

		@ApiModelProperty(value="订单总金额")
		private BigDecimal orderSumAmt;

		@ApiModelProperty(value="订单应退金额")
		private BigDecimal orderShRefundAmt;

		@ApiModelProperty(value="通道手续费")
		private BigDecimal galleryFeeAmt;

		@ApiModelProperty(value="退款原因")
		private String reason;

		@ApiModelProperty(value="订单状态")
		private String refundStatus;

		@ApiModelProperty(value="订单状态备注")
		private String refundStatusDesc;

		@ApiModelProperty(value="返回码")
		private String respCode;

		@ApiModelProperty(value="返回描述")
		private String respMsg;

		@ApiModelProperty(value="对账状态")
		private String reconStatus;

		@ApiModelProperty(value="对账日期")
		private String reconDate;

		@ApiModelProperty(value="退款源订单号")
		private String refundOriOrderId;

		@ApiModelProperty(value="落账处理状态")
		private String chargeOffStatus;

		@ApiModelProperty(value="创建时间")
		private String createdTime;

		@ApiModelProperty(value="最后更新时间")
		private String updatedTime;

	}

}
