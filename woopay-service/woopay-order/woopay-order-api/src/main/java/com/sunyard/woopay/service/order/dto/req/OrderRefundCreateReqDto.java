package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 订单退款
 * @author: ali.lv
 * @create: 2021/11/30 10:18 上午
 **/
@Slf4j
@Data
@ApiModel(value = "订单退款")
public class OrderRefundCreateReqDto implements BaseReqContentDto {

	@ApiModelProperty("来源")
	private String source;//01-接口 02-商户内管

	@ApiModelProperty("操作者编号")
	private String operatorId;

	@ApiModelProperty("操作者名称")
	private String operatorName;

	@ApiModelProperty("原支付订单号")
	private String orderId;

	@ApiModelProperty("原外部支付订单号")
	private String outOrderId;

	@ApiModelProperty("外部退款订单号")
	private String outRfndOrdId;

	@ApiModelProperty("退款父订单编号")
	private String prntOrderId;

	@ApiModelProperty("通知地址")
	private String notifyUrl;

	@ApiModelProperty("退款原因")
	private String reason;


	@Override
	public void validateParam() {

	}
}
