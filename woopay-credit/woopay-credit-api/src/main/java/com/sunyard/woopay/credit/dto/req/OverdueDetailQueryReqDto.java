package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;

/**
 * @description:逾期明细查询
 * @author: ali.lv
 * @create: 2022/5/8 7:24 下午
 **/
@Data
@ApiModel
public class OverdueDetailQueryReqDto {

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
	private LocalDate planRepayDate;

	/**
	 * 手机号码
	 */
	@ApiModelProperty(value="手机号码")
	private String phoneNumber;
}
