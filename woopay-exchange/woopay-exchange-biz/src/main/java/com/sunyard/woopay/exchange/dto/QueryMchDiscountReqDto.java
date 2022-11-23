package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @author taoye
 * @description
 * @date 2022-11-16 17:41
 */

@Data
@ApiModel(value = "大融城查询用户使用商家优惠")
public class QueryMchDiscountReqDto implements ApiReqContentDto {


	//商家id
	private String merchantId;

	//用户id
	@NotNull
	private String customerId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
