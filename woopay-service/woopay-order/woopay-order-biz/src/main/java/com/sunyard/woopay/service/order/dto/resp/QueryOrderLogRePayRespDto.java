package com.sunyard.woopay.service.order.dto.resp;

import com.sunyard.woopay.data.entity.OrderLogPay;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description:前端查询还款订单信息DTO
 * @Auther: zyf
 * @create: 2021/12/15
 */
@Data
@ApiModel(value = "前端查询还款订单信息DTO")
public class QueryOrderLogRePayRespDto {

	@ApiModelProperty("订单总条数")
	private long num;

	@ApiModelProperty("订单数据列表")
	private List<OrderLogPay> list;
}