package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 订单唤醒请求参数
 * @Author : diao.w
 * @Date : 2021/1/27 15:34
 * @Version : 1.0
 */
@Data
@ApiModel(value = "普通支付订单唤醒请求业务参数")
public class WakeGeneralReqDto implements ApiReqContentDto {

	/**
	 * 请求订单号
	 */
	@ApiModelProperty(value="请求订单号")
	private String reqOrdId;

	/**
	 * 订单信息
	 */
	@ApiModelProperty(value="订单信息")
	private GeneralOrderInfoDto orderInfoDto;

	/**
	 * 付款方信息
	 */
	@ApiModelProperty(value="付款方信息")
	private PayerInfoDto payerInfoDto;

	@Override
	public void validateParam() {

	}

}
