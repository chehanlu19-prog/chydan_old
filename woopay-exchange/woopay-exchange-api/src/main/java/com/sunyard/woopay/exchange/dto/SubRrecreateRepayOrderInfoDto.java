package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zyf
 * @program: woopay
 * @description: 还款订单预创建-子订单信息
 * @date 2021-12-02 18:37
 */
@Data
@ApiModel(value = "还款订单预创建-子订单信息")
public class SubRrecreateRepayOrderInfoDto {

	/**
	 * 还款计划编号
	 */
	@ApiModelProperty(value="还款计划编号")
	private String repayPlanId;
}
