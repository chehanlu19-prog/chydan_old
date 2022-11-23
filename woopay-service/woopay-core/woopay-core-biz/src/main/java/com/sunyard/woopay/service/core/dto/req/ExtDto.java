package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ali.lv
 * @description
 * @date 2022/04/15 14:28
 */

@Data
@ApiModel(value = "客户信息表拓展字段")
public class ExtDto {

    @ApiModelProperty(value = "小程序首页链接")
    private String url_link;

	@ApiModelProperty(value = "失效日期")
	private String expireDate;

}
