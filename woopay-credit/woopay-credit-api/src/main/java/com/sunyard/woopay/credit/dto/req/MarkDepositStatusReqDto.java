package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc 标记保证金状态dto
 * @date 2022/6/28 17:55
 */
@Data
public class MarkDepositStatusReqDto {

	/**
	 * 订单号
	 */
	@NotNull
	@ApiModelProperty(value = "订单号")
	private String orderId;

	/**
	 * 未还款计划列表
	 */
	@NotNull
	@ApiModelProperty(value = "未还款计划列表")
	private List<String> repayPlanList;
}
