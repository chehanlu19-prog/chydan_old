package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LoginInfo {

	@ApiModelProperty("登录时间 格式: YYYY-MM-DD hh24:mm:ss")
	private String loginTime;
}