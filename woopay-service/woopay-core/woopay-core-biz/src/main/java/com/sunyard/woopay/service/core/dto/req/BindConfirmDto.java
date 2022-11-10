package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "绑卡确认DTO")
public class BindConfirmDto {
	/**
	 * 机构编号
	 */
	@ApiModelProperty(value="机构编号")
	private String organId;

	@ApiModelProperty(value="短信验证码")
	private String SMSCode;

	@ApiModelProperty(value="打款验证金额")
	private String Amount;

	private String amount1;
}
