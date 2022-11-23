package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "静待码下载")
public class StatCodeDownloadReqDto {

	@ApiModelProperty(value = "门店号", required = false)
	private String storeId;

}
