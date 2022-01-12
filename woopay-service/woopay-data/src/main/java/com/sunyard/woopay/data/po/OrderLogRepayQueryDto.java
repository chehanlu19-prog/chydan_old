package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName: OrderLogRepayQueryDto
 * @Deescription: TODO
 * @Author: guangw.dang
 * @Date: 2022/1/7 14:49
 * @Version: V1.0
 **/
@Data
@ApiModel("还款账单查询")
public class OrderLogRepayQueryDto {

	/**
	 * 商户编号
	 */
	@ApiModelProperty(value = "商户编号")
	private String merchantId;

	/**
	 * 客户编号
	 */
	@ApiModelProperty(value = "客户编号")
	private String customerId;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value = "订单状态")
	private String orderStatus;

	/**
	 * 还款状态
	 */
	@ApiModelProperty(value = "还款状态")
	private String repayStatus;

	/**
	 * 支付类型
	 */
	@ApiModelProperty(value = "支付类型")
	private String bizType;

	/**
	 * 查询时间范围
	 */
	@ApiModelProperty(value = "查询时间范围")
	private String day;
}
