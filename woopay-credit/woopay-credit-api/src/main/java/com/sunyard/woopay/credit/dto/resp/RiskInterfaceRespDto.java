package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:风控返回参数
 * @author: ali.lv
 * @create: 2021/12/6 3:09 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RiskInterfaceRespDto {

	@ApiModelProperty("业务流水号")
	private String requestNo;//00000000：成功；其他：失败；

	@ApiModelProperty("返回码")
	private String recode;

	@ApiModelProperty("含义")
	private String recodeInfo;//结果信息

	@ApiModelProperty("系统工作日期")
	private String sysDate;

	@ApiModelProperty("系统时间")
	private String sysTime;

	@ApiModelProperty("系统流水号")
	private String sysSerialNo;

	@ApiModelProperty("签名")
	private String signData;

	@ApiModelProperty("业务数据")
	private DataDto data;

	@Data
	public static class DataDto{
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



}
