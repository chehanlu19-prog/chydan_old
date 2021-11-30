package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:支付通道流水表dto
 * @Auther: li.xiang
 * @create: 2021/11/30
 */
@Data
@ApiModel
public class GalleryCreateRespDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("支付通道流水号")
	private String galleryOrderId;

}
