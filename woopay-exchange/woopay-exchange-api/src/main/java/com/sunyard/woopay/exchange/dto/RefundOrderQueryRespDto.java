package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 退款订单查询响应参数
 * @date 2021-03-02 15:27:57
 */
@Data
@ApiModel(value = "退款订单查询响应业务参数")
public class RefundOrderQueryRespDto{

	/**
	 * 请求退款订单号
	 */
	@ApiModelProperty(value="请求退款订单号")
	private String reqOrdId;

	/**
	 * 退款订单号
	 */
	@ApiModelProperty(value="退款订单号")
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
	 * 退款创建时间 yyyy-MM-dd HH:mm:ss
	 */
	@ApiModelProperty(value="退款创建时间")
	private String createTime;

	/**
	 * 退款金额
	 */
	@ApiModelProperty(value="退款金额")
	private BigDecimal refAmt;

	/**
	 * 退款状态:
	 *
	 * I-已受理
	 * S-成功
	 * F-失败
	 */
	@ApiModelProperty(value="退款状态")
	private String refundStatus;

}
