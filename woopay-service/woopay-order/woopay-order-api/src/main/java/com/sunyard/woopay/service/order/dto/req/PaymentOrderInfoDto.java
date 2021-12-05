package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @description: 子订单列表
 * @author: ali.lv
 * @create: 2021/12/5 10:46 上午
 **/
@Data
@ApiModel
public class PaymentOrderInfoDto implements BaseReqContentDto{

	@ApiModelProperty("订单标题")
	private String subject;

	@ApiModelProperty("订单总金额")
	private BigDecimal sumAmt;

	@ApiModelProperty("子订单条数")
	private String num;

	@ApiModelProperty("子订单列表")
	private List<SubOrderList> subOrderList;

	@Data
	public static class SubOrderList{
		@ApiModelProperty("外部子订单号")
		private String subOutOrdId;

		@ApiModelProperty("资方编号")
		private String funderId;

		@ApiModelProperty("订单金额")
		private BigDecimal amt;

		@ApiModelProperty("商品描述")
		private Object description;

		@ApiModelProperty("还款原订单号")
		private String oriOrderId;

		@ApiModelProperty("借据号")
		private String iouId;

		@ApiModelProperty("还款计划编号")
		private String repayPlanId;
	}
	@Override
	public void validateParam() {

	}
}
