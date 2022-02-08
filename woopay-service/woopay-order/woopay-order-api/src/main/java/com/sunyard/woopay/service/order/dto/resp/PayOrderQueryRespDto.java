package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:查询订单信息DTO
 * @Auther: li.xiang
 * @create: 2021/11/29
 */
@Data
@ApiModel
public class PayOrderQueryRespDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("外部订单号")
	private String outOrderId;

	@ApiModelProperty("支付类型")
	private String bizType;

	@ApiModelProperty("业务渠道")
	private String bizChannel;

	@ApiModelProperty("支付场景")
	private String bizScenes;

	@ApiModelProperty("返回地址")
	private String returnUrl;

	@ApiModelProperty("中断地址")
	private String quitUrl;

	@ApiModelProperty("通知地址")
	private String notifyUrl;

	@ApiModelProperty("ip及其他设备信息")
	private String devcInfo;

	@ApiModelProperty(value="商户编号")
	private String merchantId;

	@ApiModelProperty(value="商户名称")
	private String merchantName;

	@ApiModelProperty(value="商户收款账簿号")
	private String inAcctNo;

	@ApiModelProperty(value="门店编号")
	private String storeId;

	@ApiModelProperty(value="门店名称")
	private String storeName;

	@ApiModelProperty(value="客户编号")
	private String customerId;

	@ApiModelProperty(value="客户名称")
	private String customerName;

	@ApiModelProperty(value="订单标题")
	private String subject;

	@ApiModelProperty(value="币种")
	private String currency;

	@ApiModelProperty(value="订单总金额")
	private BigDecimal orderSumAmt;

	@ApiModelProperty(value="订单应付金额")
	private BigDecimal orderPayAmt;

	@ApiModelProperty(value="订单实付金额")
	private BigDecimal payAmt;

	@ApiModelProperty(value="订单状态")
	private String orderStatus;

	@ApiModelProperty(value = "还款状态")
	private String repayStatus;

	@ApiModelProperty(value="订单状态备注")
	private String orderStatusDesc;

	@ApiModelProperty(value="商户备用字段")
	private String merchantRemark;

	@ApiModelProperty(value="商品信息")
	private String goodInfoList;

	@ApiModelProperty(value="禁用分期标识")
	private String disableStg;

	@ApiModelProperty(value="借据号")
	private String iouId;

	@ApiModelProperty(value="还款计划编号")
	private String repayPlanId;

	@ApiModelProperty(value="创建时间")
	private String createdTime;


	@ApiModelProperty(value = "订单支付时间")
	private String orderPayTime;

	@ApiModelProperty("商品数量")
	private String quantity;

}
