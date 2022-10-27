package com.sunyard.woopay.exchange.dto.refund.old;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 退款订单查询
 * @Author : zyf
 * @Date : 2021/11/25 10:12
 * @Version : 1.0
 */
@Data
@ApiModel(value = "退款订单查询请求业务参数")
public class QueryRefundOrderReqDto implements ApiReqContentDto {

	/**
	 * 外部退款订单号
	 */
	@ApiModelProperty(value="外部退款订单号")
	private String outRfndOrdId;

	/**
	 * 平台退款订单号
	 */
	@ApiModelProperty(value="平台退款订单号")
	private String rfndOrdId;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(outRfndOrdId) && StringUtils.isEmpty(rfndOrdId)){
			throw new ParamValidateMissException(ParamValidateError.OUT_ORDER_ID_AND_ORDER_ID_ERROR);
		}
	}

}
