package com.sunyard.woopay.exchange.dto.order.query;

import lombok.Data;

/**
 * @description:
 * @author: ali.lv
 * @create: 2022/9/8 4:27 下午
 **/
@Data
public class PayInfoList {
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
	 * 退款金额
	 */
	private String refundAmt;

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
