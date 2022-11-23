package com.sunyard.woopay.exchange.dto.order.query;

import lombok.Data;

import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/8/18 12:09
 */
@Data
class OrderInfo {

	/**
	 * 订单号
	 */
	private String orderId;
	private String orderType;
	private String customerId;
	private String customerName;
	private String orderSumAmt;
	private String orderStatus;
	private String merchantId;
	private String subject;
	private List<GoodInfoList> goodInfoList;
	private String planRepayDate;
	private String waitRepayAmt;
	private String waitPeriod;
	private String overdueDay;
}
