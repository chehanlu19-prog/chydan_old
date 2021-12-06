package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/6 10:39
 */

@Data
@ApiModel(value = "机构名称查询")
public class OrgNameQueryDto {

	@ApiModelProperty(value = "机构号", required = true)
	private String organId;
}
