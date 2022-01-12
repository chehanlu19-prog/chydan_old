package com.sunyard.woopay.service.order.dto.resp;

import com.sunyard.woopay.data.entity.OrderLogAdjust;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description:前端查询订单调整信息DTO
 * @Auther: zyf
 * @create: 2022/01/07
 */
@Data
@ApiModel(value = "前端查询订单调整信息DTO")
public class QueryOrderLogAdjustRespDto {

	@ApiModelProperty("订单总条数")
	private long num;

	@ApiModelProperty("订单数据列表")
	private List<OrderLogAdjust> list;
}