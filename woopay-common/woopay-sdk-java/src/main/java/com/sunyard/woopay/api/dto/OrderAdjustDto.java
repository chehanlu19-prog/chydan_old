package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @Description 订单调整信息
 * @Author : zyf
 * @Date : 2021/12/06 14:13
 * @Version : 1.0
 */
@Data
public class OrderAdjustDto {

	/**
	 * 调整流水编号
	 */
	private String adjustMktId;

	/**
	 * 调整金额
	 */
	private String adjustAmt;

	/**
	 * 出账账簿号
	 */
	private String outAcctNo;
}
