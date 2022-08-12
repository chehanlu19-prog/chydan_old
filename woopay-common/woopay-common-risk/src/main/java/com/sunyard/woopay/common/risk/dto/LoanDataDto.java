package com.sunyard.woopay.common.risk.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:风控贷款数据
 * @author: ali.lv
 * @create: 2021/12/6 2:43 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoanDataDto {

	@ApiModelProperty("贷款期限（月）")
	private String period;

	@ApiModelProperty("授信金额（元）")
	private String creditAmount;

	@ApiModelProperty("贷款金额（元）")
	private String loanAmount;

	@ApiModelProperty("可用金额（元）")
	private String usableAmount;

	@ApiModelProperty("年利率")
	private String rate;

	/**
	 * 1等额本息
	 * 2等额本金
	 * 3先息后本
	 * 4一次性利随本清
	 */
	@ApiModelProperty("还款方式")
	private String repayWay;

}
