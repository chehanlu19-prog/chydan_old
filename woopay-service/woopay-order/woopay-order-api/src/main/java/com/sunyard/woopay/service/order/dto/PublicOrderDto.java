package com.sunyard.woopay.service.order.dto;

import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 订单信息封装
 * @Author : diao.w
 * @Date : 2021/1/25 16:55
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单基本信息封装")
public class PublicOrderDto {

	@ApiModelProperty(value="主订单表")
	private OrdLog ordLog;
	@ApiModelProperty(value="商户订单表")
	private MchOrdLog mchOrdLog;
	@ApiModelProperty(value="商户线上支付订单表")
	private MchOrdOnlinePayLog mchOrdOnlinePayLog;

}
