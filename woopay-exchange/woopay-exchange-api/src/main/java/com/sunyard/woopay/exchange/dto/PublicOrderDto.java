package com.sunyard.woopay.exchange.dto;


import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/25 15:35
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单基本信息")
public class PublicOrderDto {

	@ApiModelProperty(value="主订单信息")
	private OrdLog ordLog;

	@ApiModelProperty(value="商户订单信息")
	private MchOrdLog mchOrdLog;

	@ApiModelProperty(value="商户线上支付订单信息")
	private MchOrdOnlinePayLog mchOrdOnlinePayLog;

}
