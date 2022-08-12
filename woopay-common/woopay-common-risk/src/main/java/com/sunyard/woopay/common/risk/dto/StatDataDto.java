package com.sunyard.woopay.common.risk.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:风控统计数据
 * @author: ali.lv
 * @create: 2021/12/6 2:57 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatDataDto {

	/**
	 * 00-线上支付
	 * 01-客户被扫支付（线下）
	 * 02-客户主扫-动态码（线下）
	 * 03-客户主扫-静态码（线下）
	 */
	@ApiModelProperty("支付场景")
	private String bizScenes;

	@ApiModelProperty("当前清账订单数")
	private String nowClearOrdNum;

	@ApiModelProperty("在途订单数")
	private String nowLoanOrdNum;

	@ApiModelProperty("在途最长逾期天数")
	private String nowLgtOvdDay;

	/**
	 * 0：否
	 * 1：是
	 */
	@ApiModelProperty("是否有同产品已放款未结清的贷款")
	private String zrLoanUnsettled;

	/**
	 * 0：否
	 * 1：是
	 */
	@ApiModelProperty("是否有贷款当前逾期")
	private String zrLoanOvd;

	@ApiModelProperty("同产品当日申请次数")
	private String zrTodayAppTimes;

	/**
	 * 0：否
	 * 1：是
	 */
	@ApiModelProperty("申请人手机号码是否有同产品在途申请订单")
	private String zrMobphonenumberapp;

	/**
	 * 0：否
	 * 1：是
	 */
	@ApiModelProperty("申请人身份证号码有同产品在途申请订单")
	private String zrIdnumberapp;
}
