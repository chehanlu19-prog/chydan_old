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


	@NotNull
	@MaxLength(64)
	private String customerId;

	/**
	 * 商户备用字段
	 */
	@Validated
	@ApiModelProperty(value = "商户备用字段")
	private MerchantRemarkDto merchantRemark;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if (merchantRemark != null && merchantRemark.getMbrInfo() != null && merchantRemark.getMbrInfo().getMbrPhn() != null && merchantRemark.getMbrInfo().getMbrPhn() != "" && !(RegularUtil.regularEx(Regulars.regEx5, merchantRemark.getMbrInfo().getMbrPhn()))) {
			throw new ParamValidateMissException(ParamValidateError.MOBILE_NUMBER_ERROR);
		}
	}

}
