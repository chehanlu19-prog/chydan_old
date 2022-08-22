package com.sunyard.woopay.exchange.dto.order.query;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author taoye
 * @version 1.0
 * @desc  * @desc
 * @date 2022/8/18 13:46
 */
@Data
public class OrdersInfo {

	/**
	 * 订单号
	 */
	private String orderId;

	/**
	 *外部订单号
	 */
	private String outOrderId;

	/**
	 *订单状态
	 */
	private String orderStatus;

	/**
	 *订单标题
	 */
	private String subject;

	/**
	 *订单金额
	 */
	private BigDecimal orderAmt;

	/**
	 *优惠金额
	 */
	private BigDecimal discountAmt;

	/**
	 *用户已付金额
	 */
	private BigDecimal paidAmt;

	/**
	 *用户应付金额
	 */
	private BigDecimal payableAmt;

	/**
	 * 创建时间
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	/**
	 * 支付完成时间
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime paidTime;
}
