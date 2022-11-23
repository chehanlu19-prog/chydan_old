package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @Description 订单调整信息
 * @Author : zyf
 * @Date : 2021/12/06 14:13
 * @Version : 1.0
 */
@Data
public class DiscountListDto {

	/**
	 * 活动编号
	 */
	private String activityId;

	/**
	 * 调整流水编号
	 */
	private String discountMktId;

	/**
	 * 调整金额
	 */
	private String discountAmt;

	/**
	 * 出账帐薄号
	 */
	private String outAcctNo;

	/**
	 * 调整名称
	 */
	private String discountName;

	/**
	 * 营销类型
	 */
	private String discountType;


}
