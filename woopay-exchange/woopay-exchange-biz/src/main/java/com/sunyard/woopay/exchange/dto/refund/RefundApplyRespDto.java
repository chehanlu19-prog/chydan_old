package com.sunyard.woopay.exchange.dto.refund;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:订单退款申请响应业务参数
 * User: li.xiang
 * Date:2022/8/29 14:23
 */
@Data
@ApiModel(value = "订单退款申请响应业务参数")
public class RefundApplyRespDto extends ApiRespContentDto {

	/**
	 * 外部退款订单号
	 */
	@ApiModelProperty(value="外部退款订单号")
	private String outRefundOrderId;

	/**
	 * 退款订单号
	 */
	@ApiModelProperty(value="退款订单号")
	private String refundOrderId;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String refundStatus;




}
