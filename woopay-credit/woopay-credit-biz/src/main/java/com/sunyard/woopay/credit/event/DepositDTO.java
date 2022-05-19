package com.sunyard.woopay.credit.event;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/5/18 17:07
 */
@Data
@Builder
public class DepositDTO {

	//订单id
	private String orderId;
	/**
	 * 类型：00-借款请求，01-借款取消，02-还款， 03-退款
	 */
	private String changeType;
	// 涉及金额
	private BigDecimal amt;
}
