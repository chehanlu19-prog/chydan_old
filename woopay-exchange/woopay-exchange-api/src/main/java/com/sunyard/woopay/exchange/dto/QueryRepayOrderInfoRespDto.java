package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


/**
 * @Description 支付订单查询
 * @Author : zyf
 * @Date : 2021/11/23 17:32
 * @Version : 1.0
 */
@Data
@ApiModel(value = "支付订单查询响应业务参数")
public class QueryRepayOrderInfoRespDto extends ApiRespContentDto {

	/**
	 * 外部订单号
	 */
	@ApiModelProperty(value="外部订单号")
	private String outOrderId;

	/**
	 * 平台订单号
	 */
	@ApiModelProperty(value="平台订单号")
	private String orderId;

	/**
	 * 业务渠道
	 */
	@ApiModelProperty(value="业务渠道")
	private String bizChannel;

	/**
	 * 请求时间
	 */
	@ApiModelProperty(value="请求时间")
	private String requestTime;
	/**
	 * 订单标题
	 */
	@ApiModelProperty(value="订单标题")
	private String subject;
	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal orderSumAmt;
	/**
	 * 订单应付金额
	 */
	@ApiModelProperty(value="订单应付金额")
	private BigDecimal orderPayAmt;
	/**
	 * 订单实付金额
	 */
	@ApiModelProperty(value="订单实付金额")
	private BigDecimal payAmt;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	private String createdTime;
	/**
	 * 营销金额
	 */
	@ApiModelProperty(value = "营销金额")
	private BigDecimal orderPayAjustAmt;
	/**
	 * 订单状态
	 */
	@ApiModelProperty(value = "订单状态")
	private String orderStatus;
	/**
	 * 子订单条数
	 */
	@ApiModelProperty(value = "子订单条数")
	private String subOrderSize;


}
