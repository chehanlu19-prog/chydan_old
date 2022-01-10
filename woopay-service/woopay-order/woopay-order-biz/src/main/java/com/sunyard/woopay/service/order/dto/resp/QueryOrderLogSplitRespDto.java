package com.sunyard.woopay.service.order.dto.resp;

import com.sunyard.woopay.data.entity.OrderLogSplit;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description:前端查询分账流水信息DTO
 * @Auther: zyf
 * @create: 2022/01/07
 */
@Data
@ApiModel(value = "前端查询分账流水信息DTO")
public class QueryOrderLogSplitRespDto {

	@ApiModelProperty("订单总条数")
	private long num;

	@ApiModelProperty("订单数据列表")
	private List<OrderLogSplit> list;
}