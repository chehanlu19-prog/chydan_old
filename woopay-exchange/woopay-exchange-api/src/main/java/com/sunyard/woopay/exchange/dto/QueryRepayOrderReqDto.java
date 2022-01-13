package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 还款订单查询
 * @Author : zyf
 * @Date : 2021/12/02 19:17
 * @Version : 1.0
 */
@Data
@ApiModel(value = "还款订单查询请求业务参数")
public class QueryRepayOrderReqDto implements ApiReqContentDto {

	/**
	 * 子外部订单号
	 */
	@ApiModelProperty(value="子外部订单号")
	private String subOutOrdId;

	/**
	 * 平台订单号
	 */
	@ApiModelProperty(value="平台订单号")
	private String orderId;

	/**
	 * 外部订单号
	 */
	@ApiModelProperty(value="外部订单号")
	private String outOrderId;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(subOutOrdId) && StringUtils.isEmpty(orderId) && StringUtils.isEmpty(orderId)){
			throw new ParamValidateMissException(ParamValidateError.OUT_ORDER_ID_AND_ORDER_ID_ERROR);
		}
	}

}
