package com.sunyard.woopay.exchange.dto.order.query;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 全额支付结果查询
 * @date 2022/8/29 9:20
 */
@Data
public class FullPayResQueryReqDto implements ApiReqContentDto {

	/**
	 * 内部订单号
	 */
	@ApiModelProperty(value = "订单号")
	private String orderId;

	@Override
	public void validateParam() {

	}
}
