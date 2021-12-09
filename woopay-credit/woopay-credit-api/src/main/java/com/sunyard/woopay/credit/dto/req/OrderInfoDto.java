package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/8 10:16 上午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderInfoDto {
	@ApiModelProperty("订单标题")
	private String subject;

	@ApiModelProperty("商户ID")
	private String merchantId;

	@ApiModelProperty("订单总金额")
	private String sumAmt;

	@ApiModelProperty("订单创建时间")
	private String createdTime;
}
