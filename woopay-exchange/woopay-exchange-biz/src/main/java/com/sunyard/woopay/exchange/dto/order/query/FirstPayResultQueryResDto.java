package com.sunyard.woopay.exchange.dto.order.query;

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

	/**
	 * 订单号
	 */
	private String orderId;

	/**
	 * 订单类型
	 */
	private String orderType;

	/**
	 * 订单来源
	 */
	private String orderSource;

	/**
	 * 产品码
	 */
	private String productCode;

	/**
	 * 订单状态
	 */
	private String orderStatus;

	/**
	 * 订单标题
	 */
	private String subject;

	/**
	 * 优惠金额
	 */
	private String discountAmt;

	/**
	 * 订单金额
	 */
	private String orderAmt;

	/**
	 * 用户已付金额
	 */
	private String paidAmt;

	/**
	 * 用户应付金额
	 */
	private String payableAmt;

	/**
	 * 创建时间
	 */
	private String createTime;

	/**
	 * 支付完成时间
	 */
	private String payTime;

	/**
	 * 跳转商家地址
	 */
	private String returnUrl;

	/**
	 * 已退金额
	 */
	private String refundAmt;

	/**
	 * 已退营销金额
	 */
	private String refundDiscountAmt;

	/**
	 * 营销调整信息
	 */
	private List<DiscountInfoList> discountInfoLists;

	/**
	 * 分期付款信息
	 */
	private List<PayInfoList> payInfoLists;

	/**
	 * 商品信息
	 */
	private List<GoodInfoList> goodInfoList;

	/**
	 * 提示信息
	 */
	private String tips;

	/**
	 * 商户信息
	 */
	private MerchantInfo merchantInfo;

	/**
	 * 客户信息
	 */
	private CustomerInfo customerInfo;
}
