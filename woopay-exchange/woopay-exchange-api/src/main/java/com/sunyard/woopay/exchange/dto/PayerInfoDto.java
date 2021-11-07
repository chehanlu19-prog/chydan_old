package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 付款方基本信息
 * @Author : diao.w
 * @Date : 2021/1/19 14:29
 * @Version : 1.0
 */
@Data
@ApiModel(value = "付款方基本信息")
public class PayerInfoDto {

	/**
	 * 付款方用户号
	 */
	@ApiModelProperty(value="付款方用户号")
	private String payerId;
}
