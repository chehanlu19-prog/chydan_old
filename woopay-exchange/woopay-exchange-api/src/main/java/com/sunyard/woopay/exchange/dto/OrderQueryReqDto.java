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
 * @description: 订单查询请求参数
 * @date 2021-03-02 15:03:20
 */
@Data
@ApiModel(value = "订单查询请求业务参数")
public class OrderQueryReqDto implements ApiReqContentDto {

	/**
	 * 请求订单号
	 */
	@ApiModelProperty(value="请求订单号")
	private String reqOrdId;

	/**
	 * 支付订单号
	 */
	@ApiModelProperty(value="支付订单号")
	private String payOrdId;

	/**
	 * 收款方用户号
	 */
	@ApiModelProperty(value="收款方用户号")
	private String sellerId;

	/**
	 * 商户请求订单号
	 */
	@ApiModelProperty(value="商户请求订单号")
	private String mchOrdId;

	/**
	 * 商户支付订单号
	 */
	@ApiModelProperty(value="商户支付订单号")
	private String mchPayOrdId;


	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(reqOrdId) && StringUtils.isEmpty(payOrdId)){
			throw new ParamValidateMissException(ParamValidateError.REQ_DATA_NO_REQ_AND_PAY_ORD_ID_ERROR);
		}
		if(StringUtils.isNotEmpty(sellerId)){
			// 传输商户号，表示查询商户订单信息，商户请求订单号与商户支付订单号不能同时为空
			if(StringUtils.isEmpty(mchOrdId) && StringUtils.isEmpty(mchPayOrdId)){
				throw new ParamValidateMissException(ParamValidateError.REQ_DATA_ERROR);
			}
		}
	}
}
