package com.sunyard.woopay.exchange.dto.order.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: ali.lv
 * @create: 2022/8/30 4:27 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiscountInfo {
	/**
	 * 调整编号
	 */
	private String id;
	/**
	 * 营销名称
	 */
	private String displayName;

	/**
	 * 营销金额
	 */
	private DiscountAmount discountAmount;
}
