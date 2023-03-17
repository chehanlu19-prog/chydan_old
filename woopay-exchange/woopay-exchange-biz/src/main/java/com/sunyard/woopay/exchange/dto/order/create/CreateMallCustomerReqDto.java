package com.sunyard.woopay.exchange.dto.order.create;

import com.kuye.chydan.service.order.dto.common.DeviceInfo;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.MinLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/8/26 16:11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateMallCustomerReqDto implements ApiReqContentDto {

	@NotNull
	@MaxLength(32)
	@MinLength(1)
	@Pattern(regexp = Regulars.regEx15)
	private String openId;

	@NotNull
	@MaxLength(32)
	@MinLength(1)
	@Pattern(regexp = Regulars.regEx15)
	private String unionId;

	@MaxLength(64)
	private String phoneNumber;


	private DeviceInfo deviceInfo;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if (StringUtils.isEmpty(deviceInfo.getIp())) {
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_DEVC_INFO_ERROR);
		}
	}
}
