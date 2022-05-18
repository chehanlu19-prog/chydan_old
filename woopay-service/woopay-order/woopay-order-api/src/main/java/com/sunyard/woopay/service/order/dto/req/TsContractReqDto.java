package com.sunyard.woopay.service.order.dto.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 分期合同请求参数dto
 * @Auther: taoye
 * @creae: 2022-4-1
 */
@Data
@ApiModel
public class TsContractReqDto {

	@ApiModelProperty("合同id")
	private String contractId;
}
