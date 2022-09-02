package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @Description 订单调整信息
 * @Author : ali.lv
 * @Date : 2021/12/06 14:13
 * @Version : 1.0
 */
@Data
public class DiscountListRespDto {

	/**
	 * 调整流水编号
	 */
	private String discountMktId;

	/**
	 * 状态
	 */
	private String status;
}
