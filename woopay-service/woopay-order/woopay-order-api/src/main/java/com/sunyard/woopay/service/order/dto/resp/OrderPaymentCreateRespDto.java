package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:还款订单创建
 * @author: ali.lv
 * @create: 2021/12/5 11:30 上午
 **/
@Data
@ApiModel(value = "还款订单创建")
public class OrderPaymentCreateRespDto {

	@ApiModelProperty(value="订单号")
	private String orderId;



}
