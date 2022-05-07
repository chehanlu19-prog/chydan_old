package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:查询订单/还款计划是否提前还款
 * @author: ali.lv
 * @create: 2022/4/29 1:48 下午
 **/
@Data
public class EarlyRepayReqDto implements ApiReqContentDto{

	@ApiModelProperty(value="还款计划列表")
	private List<RepayPlanList> repayPlanList;

	@Override
	public void validateParam() {

	}

	@Data
	public static class RepayPlanList implements ApiReqContentDto {

		@ApiModelProperty(value = "还款计划编号")
		private String repayPlanId;

		@ApiModelProperty(value="源支付订单号")
		private String payOrderId;

		@Override
		public void validateParam() {
			IntoException.isEmpty("还款计划编号",repayPlanId);
//			IntoException.isEmpty("源支付订单号",payOrderId);
		}
	}

}
