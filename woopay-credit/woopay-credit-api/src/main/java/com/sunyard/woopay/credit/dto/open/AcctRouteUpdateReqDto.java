package com.sunyard.woopay.credit.dto.open;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 修改商户默认账户路由
 * @author daoq.c
 * @date 2021-03-18 20:21:53
 */
@Data
@ApiModel(value = "修改商户默认账户路由请求参数")
public class AcctRouteUpdateReqDto implements ApiReqContentDto {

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

	@Override
	public void validateParam() {

	}
}
