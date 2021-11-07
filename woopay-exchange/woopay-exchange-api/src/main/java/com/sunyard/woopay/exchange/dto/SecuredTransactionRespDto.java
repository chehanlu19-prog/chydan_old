package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 担保交易确认响应参数
 * @date 2021-03-02 14:54:28
 */
@Data
@ApiModel(value = "担保交易确认响应参数")
public class SecuredTransactionRespDto extends ApiRespContentDto {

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
	 * 商户订单号
	 */
	@ApiModelProperty(value="商户订单号")
	private String mchOrdId;

	/**
	 * 商户支付订单号
	 */
	@ApiModelProperty(value="商户支付订单号")
	private String mchPayOrdId;

	/**
	 * 确认结算请求流水号
	 */
	@ApiModelProperty(value="确认结算请求流水号")
	private String reqConfirmId;

	/**
	 * 结算金额
	 */
	@ApiModelProperty(value="结算金额")
	private BigDecimal settleAmt;

}
