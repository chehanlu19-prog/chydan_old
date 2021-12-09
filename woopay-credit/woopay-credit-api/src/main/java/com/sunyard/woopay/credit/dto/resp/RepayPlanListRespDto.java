package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/11/26 4:42 下午
 **/
@Data
public class RepayPlanListRespDto {
	@ApiModelProperty(value="借据号")
	private String iouId;

	@ApiModelProperty(value="还款计划编号")
	private String repayPlanId;

	@ApiModelProperty(value="支付订单编号")
	private String payOrderId;

	@ApiModelProperty(value="还款订单编号")
	private String repayOrderId;

	@ApiModelProperty(value="退款订单编号")
	private String refundOrderId;

	@ApiModelProperty(value="客户编号")
	private String customerId;

	@ApiModelProperty(value="客户名称")
	private String customerName;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="资方名称")
	private String funderName;

	@ApiModelProperty(value="借款日期")
	private String borrowDate;

	@ApiModelProperty(value="币种")
	private String currency;

	@ApiModelProperty(value="计划还款日期")
	private String planRepayDate;

	@ApiModelProperty(value="计划还款金额")
	private BigDecimal planRepayAmt;

	@ApiModelProperty(value="当前期数")
	private String currentDay;

	@ApiModelProperty(value="逾期天数")
	private String overdueDay;

	@ApiModelProperty(value="逾期金额")
	private BigDecimal overdueAmt;

	@ApiModelProperty(value="实际还款日期")
	private String actualRepayDate;

	@ApiModelProperty(value="实际还款金额")
	private BigDecimal actualRepayAmt;

	@ApiModelProperty(value="还款状态")
	private String repayStatus;
}
