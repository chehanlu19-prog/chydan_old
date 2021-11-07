package com.sunyard.woopay.credit.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 交易授权码重置-获取短信验证码
 * @author daoq.c
 * @date 2021-03-18 20:21:53
 */
@Data
@ApiModel(value = "验证码获取请求参数")
public class ResetPwdSmsCodeReqDto implements ApiReqContentDto {

	/**
	 * 用户ID
	 */
	@ApiModelProperty(value="用户ID")
	private String bizUserId;

	/**
	 * 电子账簿ID
	 */
	@ApiModelProperty(value="电子账簿ID")
	private String balanceAcctId;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(bizUserId)){
			throw IntoException.BIZ_USER_ID_NO_DATA;
		}
		if(StringUtils.isEmpty(balanceAcctId)){
			throw IntoException.BALANCE_ID_NO_DATA;
		}
	}
}
