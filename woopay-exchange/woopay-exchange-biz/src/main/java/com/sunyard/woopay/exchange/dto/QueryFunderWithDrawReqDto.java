package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/7/27 14:14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryFunderWithDrawReqDto implements ApiReqContentDto {

	@NotNull
	@ApiModelProperty(value = "外部订单号")
	private String outOrderId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
