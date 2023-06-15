package com.sunyard.woopay.exchange.dto.core.customer;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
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
public class CustomerLoginReqDto implements ApiReqContentDto {

	@NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "订单号")
	private String orderId;

	@NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "用户号")
	private String customerId;

	@MaxLength(128)
	@ApiModelProperty(value = "用户名")
	private String customerName;

	@MaxLength(16)
	@ApiModelProperty(value = "用户手机号")
	private String phoneNumber;



	@Override
	public void validateParam() {
	}
}
