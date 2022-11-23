package com.sunyard.woopay.exchange.dto.order.repay;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lz
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOverdueReqDto implements ApiReqContentDto {

	@NotNull
	@RangeValues({"ORDER_WECHAT_APP"})
	@NotContainChinese
	@RangeLength(min = 1, max = 32)
	@ApiModelProperty(value = "订单来源")
	private String orderSource;
	@NotNull
	@MaxLength(64)
	private String customerId;

	@IsInteger(min = 5, max = 120)
	@ApiModelProperty(value = "支付超时时间")
	private String overTime;


	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}