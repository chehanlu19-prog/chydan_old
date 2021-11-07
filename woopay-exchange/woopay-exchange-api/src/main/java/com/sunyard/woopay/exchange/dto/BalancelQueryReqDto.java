package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 电子账簿查询接口请求业务参数
 * @date 2021-05-11 10:06:09
 * @Version 1.0
 */
@Data
@ApiModel(value = "电子账簿查询接口请求业务参数")
public class BalancelQueryReqDto implements ApiReqContentDto {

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
			throw new ParamValidateMissException(ParamValidateError.BIZ_USR_ID_NULL_ERROR);
		}
	}
}
