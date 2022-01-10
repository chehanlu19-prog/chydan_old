package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 支付订单查询
 * @Author : zyf
 * @Date : 2021/11/23 17:32
 * @Version : 1.0
 */
@Data
@ApiModel(value = "支付订单查询响应业务参数")
public class QueryPayOrderInfoRespDto extends ApiRespContentDto {

	/**
	 * 外部订单号
	 */
	@ApiModelProperty(value="外部订单号")
	private String outOrderId;

	/**
	 * 平台订单号
	 */
	@ApiModelProperty(value="平台订单号")
	private String orderId;

	/**
	 * 客户信息
	 */
	@ApiModelProperty(value="客户信息")
	private CustomerInfoDto customerInfo;

	/**
	 * 订单信息
	 */
	@ApiModelProperty(value="订单信息")
	private QueryPayOrderRespOrderInfoDto orderInfo;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String orderStatus;
	/**
	 * 对账单日期
	 */
	@ApiModelProperty(value="订单状态")
	private String billDate;

	/**
	 * 订单创建时间
	 */
	@ApiModelProperty(value="订单创建时间")
	private String createdTime;
	/**
	 * 订单支付时间
	 */
	@ApiModelProperty(value = "订单支付时间")
	private String orderPayTime;
}
