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

	@ApiModelProperty(value="借据号")
	private String iouId;

	@ApiModelProperty(value="订单类型")
	private String orderType;//1.还款 2.退款

	@ApiModelProperty(value="订单编号")
	private String orderId;

	@ApiModelProperty(value="实际还款日期")
	private Date repayDate;

	@ApiModelProperty(value="实际还款金额")
	private BigDecimal actualRepayAmt;

	@Override
	public void validateParam() {


	}
}
