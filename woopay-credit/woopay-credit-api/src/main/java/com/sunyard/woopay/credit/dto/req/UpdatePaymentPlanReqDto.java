package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @description:更新还款计划
 * @author: ali.lv
 * @create: 2021/11/23 5:02 下午
 **/
@Data
public class UpdatePaymentPlanReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="还款计划编号")
	private String repayPlanId;

	@ApiModelProperty(value="客户编号")
	private String customerId;

	@ApiModelProperty(value="借据号")
	private String iouId;

	@ApiModelProperty(value="还款订单编号")
	private String repayOrderId;

	@ApiModelProperty(value="退款订单编号")
	private String refundOrderId;

	@ApiModelProperty(value="逾期天数")
	private String overdueDay;

	@ApiModelProperty(value="逾期金额")
	private String overdueAmt;

	@ApiModelProperty(value="实际还款日期")
	private Date actualRepayDate;

	@ApiModelProperty(value="实际还款金额")
	private BigDecimal actualRepayAmt;

	@ApiModelProperty(value="用途")
	private String use;

	@ApiModelProperty(value="备用字段")
	private String remark;

	@Override
	public void validateParam() {


	}
}
