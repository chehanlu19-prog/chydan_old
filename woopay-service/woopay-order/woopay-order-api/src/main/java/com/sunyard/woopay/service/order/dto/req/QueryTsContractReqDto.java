package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description:分期合同信息DTO
 * @Auther: ty
 * @create: 2022/03/31
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class QueryTsContractReqDto {

	@ApiModelProperty("用户id")
	private String custormerId;

	@ApiModelProperty("当前页数")
	private String pageNo;

	@ApiModelProperty("每页条数")
	private String pageSize;
}

