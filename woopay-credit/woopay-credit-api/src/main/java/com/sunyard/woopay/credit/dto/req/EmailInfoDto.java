package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 发送邮件dto
 * @date 2022/6/15 23:55
 */
@Data
public class EmailInfoDto {

	@ApiModelProperty("环境")
	private String env;

	@ApiModelProperty("接口描述")
	private String inteface;

	@ApiModelProperty("报错地址")
	private String fileInfo;

	@ApiModelProperty("请求参数")
	private String param;

	@ApiModelProperty("响应结果")
	private String res;

	@ApiModelProperty("开发人姓名")
	private String name;

}
