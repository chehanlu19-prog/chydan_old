package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description:环比
 * @author: ali.lv
 * @create: 2022/5/7 9:11 下午
 **/
@Data
@ApiModel(value = "环比")
public class ComparePo {

	@ApiModelProperty(value="数值")
	private String value;

	@ApiModelProperty(value="对比昨日")
	private BigDecimal compareYesterday;

	@ApiModelProperty(value="对比上周")
	private BigDecimal compareLastWeek;
}
