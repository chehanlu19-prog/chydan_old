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
public class DiscountInfoList {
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
	private String activityId;
	/**
	 * 营销名称
	 */
	private String discountName;
	/**
	 * 营销金额
	 */
	private String discountAmt;
	/**
	 * 实际调整金额
	 */
	private String actualDiscountAmt;
	/**
	 * 出账帐薄号
	 */
	private String outAcctNo;
}
