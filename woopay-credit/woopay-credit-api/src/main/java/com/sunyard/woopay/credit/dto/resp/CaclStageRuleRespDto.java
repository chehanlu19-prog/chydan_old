package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/9 8:01 下午
 **/
@Data
public class CaclStageRuleRespDto {

	@ApiModelProperty(value = "处理结果")
	private List<RepayListDto> repayList;

	@Data
	public static class RepayListDto{

		/**
		 * 00 首付 01还款
		 */
		@ApiModelProperty(value = "状态")
		private String repayType;

		@ApiModelProperty(value = "金额")
		private String payAmt;

		@ApiModelProperty(value = "日期")
		private String repayDate;
	}
}
