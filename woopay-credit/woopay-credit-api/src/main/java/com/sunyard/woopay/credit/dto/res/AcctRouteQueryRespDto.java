package com.sunyard.woopay.credit.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 账户路由查询
 * @author daoq.c
 * @date 2021-03-18 20:21:53
 */
@Data
@ApiModel(value = "账户路由查询响应参数")
public class AcctRouteQueryRespDto {

	/**
	 * 业务系统ID
	 */
	@ApiModelProperty(value="业务系统ID")
	private String bizSysId;

	/**
	 * 账户路由ID
	 */
	@ApiModelProperty(value="账户路由ID")
	private String acctRouteId;

	/**
	 * 账户路由名
	 */
	@ApiModelProperty(value="账户路由名")
	private String acctRouteName;

}
