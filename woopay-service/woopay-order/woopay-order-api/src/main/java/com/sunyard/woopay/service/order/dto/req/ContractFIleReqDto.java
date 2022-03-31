package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import lombok.Data;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/3/31 14:32
 */

@Data
public class ContractFIleReqDto implements BaseReqContentDto {

	private String orderId;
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
