package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:分控准入总流程出参
 * @Auther: li.xiang
 * @create: 2022/1/14
 */
@Data
@ApiModel
public class RiskSpendRespDto {

	@ApiModelProperty("是否通过")
	private String allowPay;//Y 通过 N 拒绝

	@ApiModelProperty("是否可分期")
	private String canStage;//Y 可分期 N 不可分期

}
