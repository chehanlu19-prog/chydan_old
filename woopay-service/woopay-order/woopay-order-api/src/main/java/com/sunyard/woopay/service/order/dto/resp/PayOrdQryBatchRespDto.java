package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 订单列表dto
 * @author li.xiang
 * @date 2021-12-3 17:12:56
 */
@Data
@ApiModel(value = "订单列表")
public class PayOrdQryBatchRespDto {

	@ApiModelProperty("订单列表")
	List<PayOrderQueryInfoRespDto> orderList;

}

