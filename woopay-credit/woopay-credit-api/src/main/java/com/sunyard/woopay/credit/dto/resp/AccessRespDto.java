package com.sunyard.woopay.credit.dto.resp;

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
	@ApiModelProperty("业务流水号")
	private String requestNo;

	@ApiModelProperty("渠道编号")
	private String channelNo;

	@ApiModelProperty("交易类型")
	private String scene;

	@ApiModelProperty("决策结果")
	private String decisionResult;

	@ApiModelProperty("一级拒绝原因代码")
	private String riskDecisionNote1;

	@ApiModelProperty("二级拒绝原因代码")
	private String riskDecisionNote2;

	@ApiModelProperty("三级拒绝原因代码")
	private String riskDecisionNote3;

}
