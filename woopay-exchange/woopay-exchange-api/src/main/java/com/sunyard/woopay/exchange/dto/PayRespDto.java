package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.Validate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "收银台下单支付响应参数")
public class PayRespDto implements Validate {

	/**
	 * 支付宝(微信)订单号 outTradeNo
	 */
	@ApiModelProperty(value="支付宝(微信)订单号 outTradeNo")
	private String chnOrdId;

	/**
	 * 支付订单号
	 */
	@ApiModelProperty(value="支付订单号")
	private String payOrdId;

	/**
	 * 支付交易信息
	 */
	@ApiModelProperty(value="支付交易信息")
	private String payInfo;

	/**
	 * 二维码图片信息
	 */
	@ApiModelProperty(value="支付交易信息")
	private String codeImgUrl;

	/**
	 * 中金支付返回信息
	 */
	@ApiModelProperty(value="中金支付返回信息")
	private String message;

	/**
	 * 中金支付返回密钥
	 */
	@ApiModelProperty(value="中金支付返回密钥")
	private String signature;

	@Override
	public void validateParam() {

	}
}
