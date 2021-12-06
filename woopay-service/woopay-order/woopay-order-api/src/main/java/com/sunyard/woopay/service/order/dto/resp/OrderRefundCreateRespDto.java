package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:退款订单创建返回Dto
 * @author: ali.lv
 * @create: 2021/12/3 3:56 下午
 **/
@Data
@ApiModel(value = "退款订单创建")
public class OrderRefundCreateRespDto {
		@ApiModelProperty("订单号")
		private String orderId;

		@ApiModelProperty("退款状态")
		private String orderStatus;
}
