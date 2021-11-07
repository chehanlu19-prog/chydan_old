package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 订单查询应答参数
 * @Author : diao.w
 * @Date : 2021/1/27 16:20
 * @Version : 1.0
 */
@Data
@ApiModel(value = "下单应答业务参数")
public class PublicOrderRespDto extends ApiRespContentDto {

	@ApiModelProperty(value="主订单基本信息")
	private OrdLog ordLog;

	@ApiModelProperty(value="商户订单基本信息")
	private MchOrdLog mchOrdLog;

	@ApiModelProperty(value="商户线上支付订单基本信息")
	private MchOrdOnlinePayLog mchOrdOnlinePayLog;

}
