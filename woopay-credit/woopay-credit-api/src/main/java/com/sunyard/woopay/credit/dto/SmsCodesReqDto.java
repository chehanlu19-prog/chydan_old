package com.sunyard.woopay.credit.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.ValidatorUtil;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhf
 * @program: woopay
 * @description: 获取短信验证码
 * @date 2021-03-18 15:32:26
 * @Version 1.0
 */
@Data
@ApiModel(value = "验证码获取请求参数")
public class SmsCodesReqDto implements ApiReqContentDto {

	/**
	 * 手机号码
	 */
	@ApiModelProperty(value="手机号码")
	private String mobileNumber;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(mobileNumber)){
			throw IntoException.MOBILE_NUMBER_NO_DATA;
		}
		if(!ValidatorUtil.isMobile(mobileNumber)){
			IntoException.noLegal("mobileNumber", mobileNumber);
		}
	}
}
