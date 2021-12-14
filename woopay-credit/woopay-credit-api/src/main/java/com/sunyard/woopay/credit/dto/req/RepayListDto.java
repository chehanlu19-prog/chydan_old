package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/6 3:01 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RepayListDto {
	@ApiModelProperty(value = "期数")
	private String stagePhase;

	@ApiModelProperty(value = "计划还款金额")
	private String planRepayAmt;

	@ApiModelProperty(value = "计划还款日期:yyyyMMdd")
	private String planRepayDate;
}
