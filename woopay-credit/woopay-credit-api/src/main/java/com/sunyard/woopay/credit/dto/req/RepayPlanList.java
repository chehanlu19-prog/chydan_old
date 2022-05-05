package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 还款计划列表
 * @date 2022/5/5 14:03
 */
@Data
public class RepayPlanList {

	/**
	 * 还款计划编号
	 */
	@ApiModelProperty(value = "还款计划编号")
	private String repayPlanId;
}
