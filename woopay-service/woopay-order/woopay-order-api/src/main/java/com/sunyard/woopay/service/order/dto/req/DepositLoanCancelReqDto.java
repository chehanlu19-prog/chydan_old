package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author taoye
 * @version 1.0
 * @desc 订单修改收买撤销状态请求dto
 * @date 2022/6/28 17:27
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class DepositLoanCancelReqDto {

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value = "订单编号")
	private String orderId;
	/**
	 * 撤销放款状态
	 */
	@ApiModelProperty(value = "撤销放款状态")
	private String depositLoanCancel;
}
