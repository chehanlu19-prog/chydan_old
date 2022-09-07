package com.sunyard.woopay.exchange.dto.order.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description:首款支付结果查询
 * @author: ali.lv
 * @create: 2022/8/16 2:09 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FirstPayResultQueryResDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("订单类型")
	private String bizType;

	@ApiModelProperty("订单来源")
	private String sourceType;

	@ApiModelProperty("产品码")
	private String productCode;

	@ApiModelProperty("订单状态")
	private String orderStatus;

	@ApiModelProperty("订单标题")
	private String subject;

	@ApiModelProperty("优惠金额")
	private String discountAmt;

	@ApiModelProperty("订单金额")
	private String orderAmt;

	@ApiModelProperty("用户已付金额")
	private String paidAmt;

	@ApiModelProperty("用户应付金额")
	private String payableAmt;

	@ApiModelProperty("创建时间")
	private String createTime;

	@ApiModelProperty("支付完成时间")
	private String paidTime;

	@ApiModelProperty("跳转商家地址")
	private String returnUrl;

	@ApiModelProperty("营销调整信息")
	private List<DiscountInfo> discountInfo;

	@ApiModelProperty("分期付款信息")
	private List<DeferredPayInfo> deferredPayInfo;

	@ApiModelProperty("商品信息")
	private List<GoodInfo> goodInfo;

	@ApiModelProperty("提示信息")
	private String tips;

	@ApiModelProperty("商户信息")
	private MerchantInfo merchantInfo;

	@ApiModelProperty("客户信息")
	private CustomerInfo customerInfo;

}
