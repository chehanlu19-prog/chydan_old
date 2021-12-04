package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRepayInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 支付订单分页查询
 * @Author : zyf
 * @Date : 2021/12/01 17:25
 * @Version : 1.0
 */
@Data
@ApiModel(value = "支付订单分页查询响应业务参数")
public class PagingQueryPayOrderRespDto extends ApiRespContentDto {

	@ApiModelProperty(value = "订单列表")
	private List<OrderRepayInfoDto> orderInfoList;

}
