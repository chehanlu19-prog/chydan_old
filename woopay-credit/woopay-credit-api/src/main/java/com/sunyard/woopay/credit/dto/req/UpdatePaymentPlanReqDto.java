package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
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

	@ApiModelProperty(value="还款订单编号")
	private String orderId;

	@ApiModelProperty(value="实际还款金额")
	private BigDecimal actualRepayAmt;

	@Override
	public void validateParam() {
		IntoException.isEmpty("还款计划编号",repayPlanId);
		IntoException.isEmpty("还款订单编号",orderId);
		IntoException.isEmpty("实际还款金额", String.valueOf(actualRepayAmt));

	}
}
