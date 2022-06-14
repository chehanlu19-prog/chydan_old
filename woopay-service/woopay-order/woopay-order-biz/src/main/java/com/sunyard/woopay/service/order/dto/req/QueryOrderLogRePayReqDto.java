package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description: 前端查询还款订单信息DTO
 * @Auther: guangw.dang
 * @create: 2021/12/14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class QueryOrderLogRePayReqDto {


    /**
     * 订单编号
     */
    @ApiModelProperty(value = "订单编号")
    private String orderId;
    /**
     * 外部订单编号
     */
    @ApiModelProperty(value = "外部订单编号")
    private String outOrderId;
	/**
	 * 交易时间（yyyy-MM-dd HH:mm:ss）
	 */
	@ApiModelProperty(value = "交易时间")
	private List<String> requestTime;
	/**
	 * 商户编号
	 */
	@ApiModelProperty(value = "商户编号")
	private String merchantId;
	/**
	 * 商户名称
	 */
	@ApiModelProperty(value = "商户名称")
	private String merchantName;
	/**
	 * 客户编号
	 */
	@ApiModelProperty(value = "客户编号")
	private String customerId;
	/**
	 * 客户名称
	 */
	@ApiModelProperty(value = "客户名称")
	private String customerName;
	/**
	 * 订单状态
	 */
	@ApiModelProperty(value = "订单状态")
	private String orderStatus;


	/**
	 * 还款计划编号
	 */
	@ApiModelProperty(value = "还款计划编号")
	private String repayPlanId;
}