package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 分期信息
 * @Author : zyf
 * @Date : 2021/12/12 14:41
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "分期信息")
public class StageInfoDto {

    /**
     * 期数
     */
    @NotNull
    @MaxLength(8)
    @ApiModelProperty(value = "期数")
    private String stagePhase;

    /**
     * 计划还款金额
     */
    @NotNull
    @MaxLength(16)
    @ApiModelProperty(value = "计划还款金额")
    private String planRepayAmt;

	/**
	 * 计划还款日期
	 */
	@NotNull
	@MaxLength(32)
	@ApiModelProperty(value = "计划还款日期")
	private String planRepayDate;
}
