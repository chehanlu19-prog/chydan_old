package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/6 15:26
 */
@Data
@ApiModel(value = "客户名称查询")
public class CustNameResultDto {

	@ApiModelProperty(value = "客户名称")
	private String customerName;

	@ApiModelProperty(value = "客户号")
	private String customerId;

	@ApiModelProperty(value = "手机号")
	private String phoneNumber;

	private String idName;

	private String unionId;
}
