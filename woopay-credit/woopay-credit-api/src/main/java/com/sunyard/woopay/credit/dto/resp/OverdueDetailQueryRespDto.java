package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:逾期明细看板
 * @author: ali.lv
 * @create: 2022/5/7 9:32 下午
 **/
@Data
@ApiModel(value = "逾期明细看板")
public class OverdueDetailQueryRespDto {
	/**
	 * 用户编号
	 */
	@ApiModelProperty(value="用户编号")
	private String customerId;

	/**
	 * 用户名称
	 */
	@ApiModelProperty(value="用户名称")
	private String customerName;

	/**
	 * 身份证号码
	 */
	@ApiModelProperty(value="身份证号码")
	private String idNo;

	/**
	 * 手机号码
	 */
	@ApiModelProperty(value="手机号码")
	private String phoneNumber;

	/**
	 * 订单号
	 */
	@ApiModelProperty(value="订单号")
	private String payOrderId;

	/**
	 * 还款计划编号
	 */
	@ApiModelProperty(value="还款计划编号")
	private String repayPlanId;

	/**
	 * 当前期数
	 */
	@ApiModelProperty(value="当前期数")
	private String currentDay;

	/**
	 * 逾期金额
	 */
	@ApiModelProperty(value="逾期金额")
	private String overdueAmt;

	/**
	 * 计划还款日期
	 */
	@ApiModelProperty(value="计划还款日期")
	private String planRepayDate;

	/**
	 * 逾期天数
	 */
	@ApiModelProperty(value="逾期天数")
	private String overdueDay;

	/**
	 * 授信额度
	 */
	@ApiModelProperty(value="授信额度")
	private String defaultQuota;

	/**
	 * 已使用额度
	 */
	@ApiModelProperty(value="已使用额度")
	private String usedQuota;

	/**
	 * 曾用手机号
	 */
	@ApiModelProperty(value="曾用手机号")
	private String oldPhoneNumber;
}
