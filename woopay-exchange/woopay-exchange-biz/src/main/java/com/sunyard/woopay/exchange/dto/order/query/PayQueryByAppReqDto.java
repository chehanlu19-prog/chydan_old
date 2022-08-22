package com.sunyard.woopay.exchange.dto.order.query;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 支付订单查询—小程序
 * @date 2022/8/18 13:38
 */
@Data
public class PayQueryByAppReqDto implements ApiReqContentDto {

	/**
	 * 外部订单号
	 */
	private String outOrderId;

	/**
	 * 内部订单号
	 */
	private String orderId;

	@Override
	public void validateParam() {
		//必输性校验
		ParamValidateUtils.validate(this);
	}
}
