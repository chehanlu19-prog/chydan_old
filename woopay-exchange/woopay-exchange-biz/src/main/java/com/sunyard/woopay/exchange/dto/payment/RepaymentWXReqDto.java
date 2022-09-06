package com.sunyard.woopay.exchange.dto.payment;

import com.kuye.chydan.service.order.dto.common.DeviceInfo;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hanlu.che
 * @date 2022/8/29 11:24
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentWXReqDto implements ApiReqContentDto {


	@NotNull
	private String customerId;

	@NotNull
	private String openId;

	@NotNull
	private String repayOrderId;

	@NotNull
	private String 	payAmount;

	private DeviceInfo deviceInfo;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}

}
