package com.sunyard.woopay.exchange.dto.order.query;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc 支付订单查询—小程序
 * @date 2022/8/18 13:40
 */
@Data
public class PayQueryByAppRespDto {

	/**
	 * 用户信息
	 */
	private CustomersInfo customerInfo;

	/**
	 * 订单信息
	 */
	private OrdersInfo orderInfo;

	/**
	 * 商户信息
	 */
	private MerchantsInfo merchantInfo;

	/**
	 * 商品信息
	 */
	private GoodInfo goodInfo;

	/**
	 * 分期信息
	 */
	private List<PayInfo> payInfo;

	/**
	 * 分期信息
	 */
	@Data
	public static class PayInfo{

		/**
		 * 支付单号
		 */
		private String payOrderId;

		/**
		 * 序号
		 */
		private Integer seqno;

		/**
		 * 支付状态
		 */
		private String status;

		/**
		 *支付方式
		 */
		private String payType;

		/**
		 * 计划付款金额
		 */
		private String planPayAmt;

		/**
		 * 计划付款时间
		 */
		@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
		private LocalDateTime planPayDate;

		/**
		 * 支付金额
		 */
		private String payAmt;

		/**
		 * 支付时间
		 */
		@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
		private LocalDateTime payTime;

		/**
		 * 已退金额
		 */
		private BigDecimal refundAmt;

		/**
		 * 优惠金额
		 */
		private BigDecimal discountAmt;

		/**
		 * 已退营销金额
		 */
		private BigDecimal refundDiscountAmt;

	}
}
