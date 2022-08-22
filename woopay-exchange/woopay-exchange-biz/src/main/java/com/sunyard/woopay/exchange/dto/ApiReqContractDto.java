package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/3/31 13:51
 */
@Data
@NoArgsConstructor
public class ApiReqContractDto implements ApiReqContentDto {


	@NotNull
	@MaxLength(64)
	private String orderId;
	@NotNull
	@MaxLength(64)
	private String customerId;

	@Override
	public void validateParam() {
		if (StringUtils.isEmpty(this.orderId)) {
			throw new ParamValidateMissException(ApiError.LACK_ORDER_ID);
		}
		if (StringUtils.isEmpty(this.customerId)) {
			throw new ParamValidateMissException(ApiError.LACK_CUSTOMER_ID);
		}
	}


}
