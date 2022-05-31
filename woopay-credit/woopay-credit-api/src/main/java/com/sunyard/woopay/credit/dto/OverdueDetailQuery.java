package com.sunyard.woopay.credit.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:逾期明细查询
 * User: li.xiang
 * Date:2022/5/31 16:18
 */
@Data
@ApiModel
public class OverdueDetailQuery {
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
	 * 应还日期
	 */
	@ApiModelProperty(value="应还日期")
	private String planRepayDate;

	/**
	 * 手机号码
	 */
	@ApiModelProperty(value="手机号码")
	private String phoneNumber;

}
