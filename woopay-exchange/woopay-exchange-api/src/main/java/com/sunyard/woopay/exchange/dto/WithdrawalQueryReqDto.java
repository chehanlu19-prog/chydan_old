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
 * @description: 提现查询请求参数
 * @date 2021-05-11 10:06:09
 * @Version 1.0
 */
@Data
@ApiModel(value = "提现查询接口请求业务参数")
public class WithdrawalQueryReqDto implements ApiReqContentDto {

	/**
	 * 业务系统请求订单号
	 */
	@ApiModelProperty(value="提现请求订单号")
	private String reqWithdrawalsId;

	/**
	 * 平台记账订单号
	 */
	@ApiModelProperty(value="平台记账订单号")
	private String withdrawalsId;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(reqWithdrawalsId) && StringUtils.isEmpty(withdrawalsId)){
			throw new ParamValidateMissException(ParamValidateError.REQ_WITH_DRAWAL_ID_AND_WITH_DRAWALS_ID_NULL_ERROR);
		}
	}
}
