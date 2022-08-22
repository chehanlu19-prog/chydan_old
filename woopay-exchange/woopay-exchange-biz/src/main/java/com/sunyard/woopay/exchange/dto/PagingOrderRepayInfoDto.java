package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.service.order.dto.resp.RepayPlanDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description:订单，还款计划dto
 * @Auther: zyf
 * @create: 2021/12/04
 */
@Data
@ApiModel
public class PagingOrderRepayInfoDto {
	@ApiModelProperty(value = "外部订单号")
	private String outOrderId;

	@ApiModelProperty(value = "订单号")
	private String orderId;

	@ApiModelProperty(value = "支付类型")
	private String bizType;

	@ApiModelProperty(value = "商户号")
	private String merchantId;

	@ApiModelProperty(value = "业务渠道")
	private String bizChannel;

	@ApiModelProperty(value = "订单总金额")
	private String paySumAmt;

	@ApiModelProperty(value = "订单第一次支付金额")
	private String payAmt;

	@ApiModelProperty(value = "订单支付时间")
	private String orderPayTime;

	@ApiModelProperty(value = "订单状态")
	private String orderStatus;

	@ApiModelProperty(value = "还款状态")
	private String repayStatus;

	@ApiModelProperty(value = "商品数量")
	private String quantity;

	@ApiModelProperty(value = "商品信息")
	private Object goodInfoList;

	@ApiModelProperty(value = "还款计划列表")
	private List<RepayPlanDto> repayPlanList;

}
