package com.sunyard.woopay.exchange.dto.order.query;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 支付订单查询—小程序
 * @date 2022/8/25 10:53
 */
@Data
public class QueryByAppReqDto implements ApiReqContentDto {

	/**
	 * 内部订单号
	 */
	@ApiModelProperty(value="订单号")
	private String orderId;

	/**
	 * 外部订单号
	 */
	@ApiModelProperty(value="外部订单号")
	private String outOrderId;

	@ApiModelProperty(value="用户号")
	private String customerId;

	@Override
	public void validateParam() {

	}
}
