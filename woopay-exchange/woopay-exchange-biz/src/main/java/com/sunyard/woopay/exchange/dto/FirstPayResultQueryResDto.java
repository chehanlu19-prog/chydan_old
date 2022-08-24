package com.sunyard.woopay.exchange.dto;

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

	private String result;

	private String resultMsg;

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("订单类型")
	private String bizType;

	@ApiModelProperty("订单来源")
	private String sourceType;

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

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class DiscountInfo{
		/**
		 * 调整编号
		 */
		private String id;
		/**
		 * 营销名称
		 */
		private String displayName;

		/**
		 * 营销金额
		 */
		private DiscountAmount discountAmount;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class DiscountAmount{

		/**
		 * 金额
		 */
		private String amount;

		/**
		 * 币种
		 */
		private String currency;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class DeferredPayInfo{

		/**
		 * 序号
		 */
		private int seqno;

		/**
		 * 状态
		 */
		private String status;

		/**
		 * 支付方式
		 */
		private String payType;

		/**
		 * 支付时间
		 */
		private String payTime;

		/**
		 * 计划付款时间
		 */
		private String planPayDate;

		/**
		 * 支付金额
		 */
		private String payAmt;

		/**
		 * 计划付款金额
		 */
		private String planPayAmt;

		/**
		 * 已退金额
		 */
		private String refundAmt;

		/**
		 * 优惠金额
		 */
		private String discountAmt;

		/**
		 * 已退营销金额
		 */
		private String refundDiscountAmt;

		/**
		 * 逾期支付金额
		 */
		private String overduePayAmt;

		/**
		 * 逾期天数
		 */
		private Integer overdueDays;

		/**
		 * 支付单号
		 */
		private String payOrderId;

		/**
		 * 买断标识
		 */
		private String buyoutFlag;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class GoodInfo{

		/**
		 * 商品名称
		 */
		private String goodName;

		/**
		 * 商品价格
		 */
		private int goodPrice;

		/**
		 * 数量
		 */
		private int quantity;

		/**
		 * 商品图片
		 */
		private String goodImage;

		/**
		 * 品牌名称
		 */
		private String mrchntName;

		/**
		 * 商品类目
		 */
		private String goodsCategory;

		/**
		 * 商品Id
		 */
		private String goodId;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class MerchantInfo{

		/**
		 * 商户号
		 */
		private String merchantId;

		/**
		 * 商户名称
		 */
		private String merchantName;

		/**
		 * 商家小程序ID
		 */
		private String appId;

		/**
		 * 商户别名
		 */
		private String aliaseName;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class CustomerInfo{

		/**
		 * 客户ID
		 */
		private String customerId;

		/**
		 * 客户名称
		 */
		private String customerName;
	}
}
