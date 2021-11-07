package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 订单撤销请求参数
 * @date 2021-03-02 14:48:11
 */
@Data
@ApiModel(value = "订单撤销请求业务参数")
public class CancelOrderReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="请求撤销单号")
	private String reqRefOrdId;

	@ApiModelProperty(value="请求订单号")
	private String reqOrdId;

	@Override
	public void validateParam() {

	}
}
