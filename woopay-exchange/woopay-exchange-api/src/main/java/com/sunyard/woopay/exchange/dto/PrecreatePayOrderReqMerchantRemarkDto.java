package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zyf
 * @program: woopay
 * @description: 支付订单预创建-商户备用字段
 * @date 2021-11-30 17:24
 */
@Data
@ApiModel(value = "商户备用字段")
public class PrecreatePayOrderReqMerchantRemarkDto {

	/**
	 * 用户消费行为信息
	 */
	@ApiModelProperty(value="用户消费行为信息")
	private Object custHstCspInfo;

	/**
	 * 会员信息
	 */
	@ApiModelProperty(value="会员信息")
	private Object mbrInfo;




}
