package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @description:更新还款计划
 * @author: ali.lv
 * @create: 2021/11/23 5:02 下午
 **/
@Data
public class UpdatePaymentPlanReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="还款计划列表")
	private List<RepayPlanList> repayPlanList;

	@ApiModelProperty(value="放款状态")
	private String loanStatus;

	@Data
	public static class RepayPlanList implements ApiReqContentDto{

		@ApiModelProperty(value="还款计划编号")
		private String repayPlanId;

		@ApiModelProperty(value="还款订单编号")
		private String repayOrderId;

		@ApiModelProperty(value="通道交易流水号")
		private String galleryOrderId;

		@ApiModelProperty(value="实际还款金额")
		private String repayAmt;

		@ApiModelProperty(value="交易时间")
		private String transTime;

		@Override
		public void validateParam() {
			IntoException.isEmpty("还款计划编号",repayPlanId);
			IntoException.isEmpty("还款订单编号",repayOrderId);
			IntoException.isEmpty("通道交易流水号",galleryOrderId);
			IntoException.isEmpty("实际还款金额", repayAmt);
		}
	}

	@Override
	public void validateParam() {

	}
}
