package com.sunyard.woopay.credit.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author daoq.c
 * @program: woopay
 * @description: 交易授权码修改响应参数
 * @date 2021-03-18 15:32:26
 * @Version 1.0
 */
@Data
@ApiModel(value = "交易授权码修改响应参数")
public class UpdateBalancePwdRespDto {

	/**
	 * 用户ID
	 */
	@ApiModelProperty(value="用户ID")
	private String bizUserId;

	/**
	 * 电子账簿ID
	 */
	@ApiModelProperty(value="电子账簿ID")
	private String balanceAcctId;

	/**
	 * 修改状态
	 */
	@ApiModelProperty(value="修改状态（S-成功 F-失败）")
	private String status;

}
