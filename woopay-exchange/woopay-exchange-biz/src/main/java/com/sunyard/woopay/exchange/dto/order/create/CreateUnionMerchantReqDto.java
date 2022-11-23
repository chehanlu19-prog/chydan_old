package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.MatchPatternList;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.exchange.dto.MerchantRemarkDto;
import com.sunyard.woopay.exchange.dto.ScenesInfoDto;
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
public class CreateUnionMerchantReqDto implements ApiReqContentDto {


	@NotNull
	@MaxLength(64)
	private String merchantId;

	private String merchantName;

	/**
	 * app
	 */
	@ApiModelProperty(value = "appId")
	private String  appId;


	/**
	 * 返回地址
	 */

	@ApiModelProperty(value = "返回地址")
	private String returnUrl;

	/**
	 * 中断地址
	 */
	@ApiModelProperty(value = "中断地址")
	private String quitUrl;

	/**
	 * 通知地址
	 */
	@MatchPatternList(regexp = {"", Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
	@ApiModelProperty(value = "通知地址")
	private String notifyUrl;


	/**
	 * 门店编号
	 */
    @NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "门店编号")
	private String storeId;

	/**
	 * 门店名称
	 */
	@MaxLength(256)
	@ApiModelProperty(value = "门店名称")
	private String storeName;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if (returnUrl != null && !returnUrl.equals("") && (returnUrl.length() < 8 || returnUrl.length() > 255)) {
			throw new ParamValidateMissException(ParamValidateError.RETURNURL_ILL_ERROR);
		}
		if (quitUrl != null && !quitUrl.equals("") && (quitUrl.length() < 8 || quitUrl.length() > 255)) {
			throw new ParamValidateMissException(ParamValidateError.QUITURL_ILL_ERROR);
		}
		if (notifyUrl != null && !notifyUrl.equals("") && (notifyUrl.length() < 8 || notifyUrl.length() > 255)) {
			throw new ParamValidateMissException(ParamValidateError.NOTIFYURL_ILL_ERROR);
		}

	}

}
