package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.util.List;

/**
 * @description:首款支付结果查询
 * @author: ali.lv
 * @create: 2022/8/16 2:09 下午
 **/
@Data
public class FirstPayResultQueryResponse extends WoopayResponseContent {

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
	private List<GoodInfo> goodInfoList;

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

	@Data
	public static class DiscountInfoList{
		/**
		 * 调整流水编号
		 */
		private String discountMktId;
		/**
		 * 营销类型
		 */
		private String discountType;
		/**
		 * 活动Id
		 */
		private String activity;
		/**
		 * 营销名称
		 */
		private String discountName;
		/**
		 * 出账帐薄号
		 */
		private String outAcctNo;
	}

	@Data
	public static class PayInfoList{

		/**
		 * 序号
		 */
		private int seqno;

		/**
		 * 支付子单号
		 */
		private String subOrderId;

		/**
		 * 状态
		 */
		private String status;

		/**
		 * 支付方式
		 */
		private String payType;

		/**
		 * 计划付款时间
		 */
		private String planRepayDate;

		/**
		 * 计划付款金额
		 */
		private String planRepayAmt;

		/**
		 * 支付金额
		 */
		private String paidAmt;

		/**
		 * 优惠金额
		 */
		private String discountAmt;

		/**
		 * 支付时间
		 */
		private String paidTime;

		/**
		 * 逾期支付金额
		 */
		private String overdueAmt;

		/**
		 * 逾期天数
		 */
		private String overdueDays;
		/**
		 * 已退营销金额
		 */
		private String refundDiscountAmt;

		/**
		 * 支付单号
		 */
		private String payNo;

		/**
		 * 买断标识
		 */
		private String depositLoanStatus;
	}

	@Data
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
		private String brandName;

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
		private String merchantAppId;

		/**
		 * 商户别名
		 */
		private String aliaseName;

		/**
		 * 门店Id
		 */
		private String storeId;

		/**
		 * 门店名称
		 */
		private String storeName;
	}

	@Data
	public static class CustomerInfo{

		/**
		 * 客户ID
		 */
		private String customerId;

		/**
		 * 客户名称
		 */
		private String customerName;
		/**
		 * 客户名称
		 */
		private String customerPhone;
	}
}
