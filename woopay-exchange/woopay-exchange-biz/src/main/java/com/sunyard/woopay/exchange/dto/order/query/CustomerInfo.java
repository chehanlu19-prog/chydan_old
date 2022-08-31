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
public class CustomerInfo {

	/**
	 * 客户ID
	 */
	private String customerId;

	/**
	 * 客户名称
	 */
	private String customerName;
}
