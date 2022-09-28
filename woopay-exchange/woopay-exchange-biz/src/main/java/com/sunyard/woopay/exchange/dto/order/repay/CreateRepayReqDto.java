package com.sunyard.woopay.exchange.dto.order.repay;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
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
public class CreateRepayReqDto implements ApiReqContentDto {

	@NotNull
	@RangeValues({"ORDER_WECHAT_APP"})
	@NotContainChinese
	@RangeLength(min = 1, max = 32)
	@ApiModelProperty(value = "订单来源")
	private String orderSource;

	@NotNull
	@MaxLength(64)
	private String customerId;

	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 12, max = 64)
	@ApiModelProperty(value = "外部订单号")
	private String payOrderId;


	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}