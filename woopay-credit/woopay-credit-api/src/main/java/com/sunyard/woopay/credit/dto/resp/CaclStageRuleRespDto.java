package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/9 8:01 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaclStageRuleRespDto {

    @ApiModelProperty(value = "处理结果")
    private List<RepayListDto> repayList;

    //0-可分期 1-不可分期
	@ApiModelProperty(value = "是否可以分期")
	private String isStage;

	@ApiModelProperty(value = "不可分期原因")
	private String stageResult;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayListDto {

        @ApiModelProperty(value = "期数")
        private String stagePhase;

        @ApiModelProperty(value = "计划还款金额")
        private String planRepayAmt;

        @ApiModelProperty(value = "计划还款日期:yyyyMMdd")
        private String planRepayDate;
    }

    public static RepayListDto build(String stagePhase, String planRepayAmt, String planRepayDate) {
        return new RepayListDto(stagePhase, planRepayAmt, planRepayDate);
    }

    public static CaclStageRuleRespDto build(List<RepayListDto> repayList,String isStage,String stageResult) {
        return new CaclStageRuleRespDto(repayList,isStage,stageResult);
    }
}
