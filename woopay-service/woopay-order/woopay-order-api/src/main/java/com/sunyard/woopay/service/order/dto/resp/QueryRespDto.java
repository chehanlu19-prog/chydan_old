package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description:用户订单列表查询dto
 * @Auther: li.xiang
 * @create: 2021/12/1
 */
@Data
@ApiModel
public class QueryRespDto {

	@ApiModelProperty(value = "订单列表")
	private List<OrderRepayInfoDto> orderInfoList;
}
