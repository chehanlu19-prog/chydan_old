package com.sunyard.woopay.exchange.dto.order.query;

import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 用户信息
 * @date 2022/8/18 13:44
 */
@Data
public class CustomersInfo {

	/**
	 * 客户Id
	 */
	private String customerId;

	/**
	 * 客户名称
	 */

	private String customerName;
}
