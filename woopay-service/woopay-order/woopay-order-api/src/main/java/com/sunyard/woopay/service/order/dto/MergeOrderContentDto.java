package com.sunyard.woopay.service.order.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description 合并支付订单封装
 * @Author : daoq.c
 * @Date : 2021/2/1 10:20
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "合单支付订单封装类")
public class MergeOrderContentDto {

	@ApiModelProperty(value="主订单信息")
	private OrdLogDto ordLogDto;
	@ApiModelProperty(value="商户订单信息数组")
	private List<MchOrdLogDto> mchOrdLogDtos;
	@ApiModelProperty(value="商户线上支付订单信息数组")
	private List<MchOrdOnlinePayLogDto> mchOrdOnlinePayLogDtos;

}
