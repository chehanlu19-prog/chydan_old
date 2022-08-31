package com.sunyard.woopay.exchange.dto.order.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: ali.lv
 * @create: 2022/8/30 4:26 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeferredPayInfo {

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
