package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 机构用户名称返回
 * @author: jiy.fang
 * @create: 2021-12-04 09:37
 **/
@Data
@ApiModel
public class OrgAndCustNameResultDto {

	@ApiModelProperty(value = "机构名称")
	private String orgName;

	@ApiModelProperty(value = "客户名称")
	private String customerName;

}
