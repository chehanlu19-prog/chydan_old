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
 * @description: 退款订单查询请求参数
 * @date 2021-03-02 15:27:26
 */
@Data
@ApiModel(value = "退款订单查询请求业务参数")
public class RefundOrderQueryReqDto implements ApiReqContentDto {

	/**
	 * 请求退款订单号
	 */
	@ApiModelProperty(value="请求退款订单号")
	private String reqRefOrdId;

	/**
	 * 退款订单号
	 */
	@ApiModelProperty(value="退款订单号")
	private String refOrdId;

	/**
	 * 收款方用户号
	 */
	@ApiModelProperty(value="收款方用户号")
	private String sellerId;


	@Override
	public void validateParam() {

		if(StringUtils.isEmpty(reqRefOrdId) && StringUtils.isEmpty(refOrdId)){
			throw new ParamValidateMissException(ParamValidateError.REQ_FEF_AND_REF_ORD_ID_NULL_ERROR);
		}

		if(StringUtils.isEmpty(sellerId) ){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_SELLER_ID_ERROR);
		}

	}
}
