package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:查询订单/还款计划是否提前还款
 * @author: ali.lv
 * @create: 2022/4/29 1:48 下午
 **/
@Data
public class EarlyRepayRespDto {

	@ApiModelProperty(value="是否是提前还款订单")
	private Boolean isPrepayOrder;

	@ApiModelProperty(value="是否是当日首次提前还款订单客户")
	private Boolean isPrepayCust;

	@ApiModelProperty(value="是否是提前清账订单")
	private Boolean isAdvanceCleanOrder;

	@ApiModelProperty(value="是否是提前清账客户")
	private Boolean isAdvanceCleanCust;

	@ApiModelProperty(value="是否是逾期还款订单")
	private Boolean isOvdRepayOrder;

//	@ApiModelProperty(value="是否是清账订单")
//	private Boolean isCleanOrder;

}
