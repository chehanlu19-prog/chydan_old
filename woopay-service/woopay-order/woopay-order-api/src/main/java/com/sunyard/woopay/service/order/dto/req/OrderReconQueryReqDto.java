package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description:对账查询订单信息DTO
 * @Auther: daoq.c
 * @create: 2021/11/29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class OrderReconQueryReqDto {

	@ApiModelProperty(value = "商户号")
	private String merchantId;

	@ApiModelProperty(value = "对账日")
	private String reconDate;

	@ApiModelProperty(value = "通道编号")
	private String galleryId;

	@ApiModelProperty(value = "页数")
	private int pageNo;

	@ApiModelProperty(value = "条数")
	private int pageSize;
}
