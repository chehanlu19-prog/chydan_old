package com.sunyard.woopay.exchange.dto.order.close;

import com.kuye.chydan.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author hanlu.che
 * @date 2023/2/23 10:29
 */
@Data
@AllArgsConstructor
public class ColseOrderReqDto implements ApiReqContentDto {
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

	/**
	 * 商户号
	 */
//	@NotNull
	@ApiModelProperty(value="外部订单号")
	private String merchantId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if(StringUtils.isEmpty(orderId) && StringUtils.isEmpty(outOrderId)){
			throw new ParamValidateMissException(ParamValidateError.OUT_ORDER_ID_AND_ORDER_ID_ERROR);
		}
	}
}
