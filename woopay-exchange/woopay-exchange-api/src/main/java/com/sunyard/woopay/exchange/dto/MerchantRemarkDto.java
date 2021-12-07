package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @Description 商户备用字段
 * @Author : zyf
 * @Date : 2021/12/06 14:22
 * @Version : 1.0
 */
@Data
@ApiModel(value = "商户备用字段 ")
public class MerchantRemarkDto {

	/**
	 * 用户消费行为信息
	 */
	@ApiModelProperty(value="用户消费行为信息")
	private Map custHstCspInfo;

	/**
	 * 会员信息
	 */
	@ApiModelProperty(value="会员信息")
	private Map mbrInfo;
}
