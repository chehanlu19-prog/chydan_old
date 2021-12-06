package com.sunyard.woopay.service.core.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/6 10:41
 */

@Data
@ApiModel("机构名称查询")
public class OrgNameResultDto {

	@ApiModelProperty(value = "机构ID")
	private String organId;

	@ApiModelProperty(value = "机构名称")
	private String name;
}
