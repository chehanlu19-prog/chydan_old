package com.sunyard.woopay.service.core.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/24
 */
@Data
@ApiModel
public class AccessRespDto {
	@ApiModelProperty("决策结果")
	private String decisionResult;

	@ApiModelProperty("一级拒绝原因代码")
	private String riskDecisionNote1;

	@ApiModelProperty("二级拒绝原因代码")
	private String riskDecisionNote2;

	@ApiModelProperty("三级拒绝原因代码")
	private String riskDecisionNote3;

	@ApiModelProperty("建议授信额度")
	private String adviseAmount;

	@ApiModelProperty("建议利率")
	private String adviseRate;

	@ApiModelProperty("状态信息")
	private String statusMsg;

	@ApiModelProperty("交易类型")
	private String scene;

}
