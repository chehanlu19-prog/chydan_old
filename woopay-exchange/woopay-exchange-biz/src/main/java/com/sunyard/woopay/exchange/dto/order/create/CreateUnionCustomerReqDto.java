package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.exchange.dto.MerchantRemarkDto;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModelProperty;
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
public class CreateUnionCustomerReqDto implements ApiReqContentDto {


	@MaxLength(64)
	private String customerId;

	@MaxLength(64)
	private String outCustomerId;

	/**
	 * 用户额外信息
	 */
	@Validated
	@ApiModelProperty(value = "用户额外信息")
	private CreateUnionMerchantRemarkDto customerRemark;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if (customerRemark != null && customerRemark.getMbrInfo() != null && customerRemark.getMbrInfo().getMbrPhn() != null
				&& customerRemark.getMbrInfo().getMbrPhn() != "" && !(RegularUtil.regularEx(Regulars.regEx5, customerRemark.getMbrInfo().getMbrPhn()))) {
			throw new ParamValidateMissException(ParamValidateError.MOBILE_NUMBER_ERROR);
		}
	}

}
