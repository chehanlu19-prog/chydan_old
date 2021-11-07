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
 * @description: 担保交易请求参数
 * @date 2021-03-16 15:32:26
 * @Version 1.0
 */
@Data
@ApiModel(value = "担保交易请求参数")
public class GuaranteeReqDto implements ApiReqContentDto {

	/**
	 * 确认结算请求流水号
	 */
	@ApiModelProperty(value="确认结算请求流水号")
	private String reqConfirmId;
	/**
	 * 收款方用户号
	 */
	@ApiModelProperty(value="收款方用户号")
	private String sellerId;
	/**
	 * 商户订单号
	 */
	@ApiModelProperty(value="商户订单号")
	private String mchOrdId;
	/**
	 * 商户支付订单号
	 */
	@ApiModelProperty(value="商户支付订单号")
	private String mchPayOrdId;



	@Override
	public void validateParam() {

		//非空校验
		if(StringUtils.isEmpty(mchOrdId) && StringUtils.isEmpty(mchPayOrdId)){
			throw new ParamValidateMissException(ParamValidateError.REQ_DATA_ERROR);
		}
		if(StringUtils.isEmpty(reqConfirmId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_NO_REQ_GUARANT_ORD_ID_ERROR);
		}
		if(StringUtils.isEmpty(sellerId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_SELLER_ID_ERROR);
		}

		//格式校验


	}
}
