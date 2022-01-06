package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 提现查询
 * @Author : zyf
 * @Date : 2021/11/28 09:47
 * @Version : 1.0
 */
@Data
@ApiModel(value = "提现查询请求业务参数")
public class QueryWithdrawReqDto implements ApiReqContentDto {

	/**
	 * 外部提现订单号
	 */
	@ApiModelProperty(value="外部提现订单号")
	private String outWithdrawId;

	/**
	 * 提现订单号
	 */
	@ApiModelProperty(value="提现订单号")
	private String withdrawId;



	@Override
	public void validateParam() {
		//必输性校验
		if(StringUtils.isEmpty(outWithdrawId) && StringUtils.isEmpty(withdrawId)){
			throw new ParamValidateMissException(ParamValidateError.OUT_ORDER_ID_AND_ORDER_ID_ERROR);
		}

	}

}
