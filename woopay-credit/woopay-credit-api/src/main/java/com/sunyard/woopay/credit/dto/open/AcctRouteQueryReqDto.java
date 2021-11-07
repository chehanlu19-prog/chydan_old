package com.sunyard.woopay.credit.dto.open;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 账户路由查询
 * @author daoq.c
 * @date 2021-03-18 20:21:53
 */
@Data
@ApiModel(value = "账户路由查询请求参数")
public class AcctRouteQueryReqDto implements ApiReqContentDto {

	/**
	 * 业务系统ID
	 */
	@ApiModelProperty(value="业务系统ID")
	private String bizSysId;

	@Override
	public void validateParam() {

	}
}
