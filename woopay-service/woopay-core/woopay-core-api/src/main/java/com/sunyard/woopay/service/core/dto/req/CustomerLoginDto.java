package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @version 1.0
 * @Description 用户登录信息
 * @Author: lvzhen
 * @Date: 2022/6/13 13:52
 */

@Data
@ApiModel(value = "用户登录信息")
public class CustomerLoginDto {

	@ApiModelProperty(value = "外部订单号")
	private String outOrderId;


	@ApiModelProperty(value = "用户号")
	private String customerId;

	@ApiModelProperty(value = "用户名")
	private String customerName;

	@ApiModelProperty(value = "用户手机号")
	private String phoneNumber;

	@ApiModelProperty(value = "识别号")
	private String unionId;


	@ApiModelProperty(value = "openId")
	private String openId;

	@ApiModelProperty(value = "设备信息")
	private DevcInfo devcInfo;

	@ApiModelProperty(value = "登录信息")
	private LoginInfo loginInfo;


}
