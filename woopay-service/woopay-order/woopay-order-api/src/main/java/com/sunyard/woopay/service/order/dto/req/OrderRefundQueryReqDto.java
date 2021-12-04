package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:退款订单查询
 * @author: ali.lv
 * @create: 2021/12/4 9:57 上午
 **/
@Slf4j
@Data
@ApiModel(value = "退款订单查询")
public class OrderRefundQueryReqDto implements BaseReqContentDto {

	@ApiModelProperty("外部退款订单号")
	private String outRfndOrdId;

	@Override
	public void validateParam() {
		OrderException.isEmpty("外部退款订单号",outRfndOrdId);
	}
}
