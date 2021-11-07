package com.sunyard.woopay.credit.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhf
 * @program: woopay
 * @description: 获取短信验证码
 * @date 2021-03-18 15:32:26
 * @Version 1.0
 */
@Data
@ApiModel(value = "验证码获取响应参数")
public class SmsCodesRespDto {

	/**
	 * 手机号码
	 */
	@ApiModelProperty(value="手机号码")
	private String mobileNumber;

	/**
	 * 获取状态
	 */
	@ApiModelProperty(value="获取状态（S-成功 F-失败）")
	private String status;

}
