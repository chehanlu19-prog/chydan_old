package com.sunyard.woopay.exchange.dto.order.repay;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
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
	private String orderSource;
	@NotNull
	private String customerId;
	@NotNull
	private String payOrderId;


	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}