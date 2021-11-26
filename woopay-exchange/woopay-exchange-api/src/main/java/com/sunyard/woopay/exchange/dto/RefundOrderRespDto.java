package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


/**
 * @Description 订单退款申请
 * @Author : zyf
 * @Date : 2021/11/24 15:02
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单退款申请响应业务参数")
public class RefundOrderRespDto extends ApiRespContentDto {

	/**
	 * 外部退款订单号
	 */
	@ApiModelProperty(value="外部退款订单号")
	private String outRfndOrdId;

	/**
	 * 退款订单号
	 */
	@ApiModelProperty(value="退款订单号")
	private String rfndOrdId;

	/**
	 * 退款金额
	 */
	@ApiModelProperty(value="退款金额")
	private BigDecimal rfndAmt;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String orderStatus;




}
