package com.sunyard.woopay.service.calc.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/4 16:54
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "手续费计算返回")
public class CalcuFeeRespDto {

	@ApiModelProperty(value = "手续费金额")
	private BigDecimal feeAmt;
}
