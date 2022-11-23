package com.sunyard.woopay.service.core.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "机构所有门店是否生成静态码返回")
public class StaticCodeFlagRespDto {

	@ApiModelProperty(value = "true-已全部生成 flase-未全部生成")
	private String flag;


	@ApiModelProperty(value = "未生成静态码门店数量")
	private int notGenerateNum;

}
