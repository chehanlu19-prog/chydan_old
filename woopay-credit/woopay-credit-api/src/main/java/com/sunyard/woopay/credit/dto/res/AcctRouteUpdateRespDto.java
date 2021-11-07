package com.sunyard.woopay.credit.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 修改商户默认账户路由
 * @author daoq.c
 * @date 2021-03-18 20:21:53
 */
@Data
@ApiModel(value = "修改商户默认账户路由响应参数")
public class AcctRouteUpdateRespDto {

	/**
	 * 用户ID
	 */
	@ApiModelProperty(value="用户ID")
	private String bizUserId;

	/**
	 * 账户路由ID
	 */
	@ApiModelProperty(value="账户路由ID")
	private String acctRouteId;

	/**
	 * 修改状态
	 */
	@ApiModelProperty(value="修改状态（S-成功 F-失败）")
	private String status;
}
