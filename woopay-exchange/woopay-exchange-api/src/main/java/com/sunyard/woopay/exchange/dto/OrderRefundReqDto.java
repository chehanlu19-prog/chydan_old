package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 订单退款请求参数
 * @date 2021-03-02 14:36:29
 */
@Data
@ApiModel(value = "订单退款请求业务参数")
public class OrderRefundReqDto implements ApiReqContentDto {

	/**
	 * 请求退款单号
	 */
	@ApiModelProperty(value="请求退款单号")
	private String reqRefOrdId;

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

	/**
	 * 退款原因
	 */
	@ApiModelProperty(value="退款原因")
	private String reason;

	/**
	 * 退款金额
	 */
	@ApiModelProperty(value="退款金额")
	private BigDecimal refAmt;

	/**
	 * 操作员
	 */
	@ApiModelProperty(value="操作员")
	private String operator;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(reqRefOrdId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_REQ_ORD_ID_ERROR);
		}
		if(StringUtils.isEmpty(sellerId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_SELLER_ID_ERROR);
		}
		if(StringUtils.isEmpty(mchOrdId) && StringUtils.isEmpty(mchPayOrdId)){
			throw new ParamValidateMissException(ParamValidateError.REQ_DATA_ERROR);
		}
		if(refAmt.compareTo(BigDecimal.ZERO)<=0){
			throw new ParamValidateMissException(ParamValidateError.REQ_REF_AMT_ERROR);
		}

	}

}
