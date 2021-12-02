package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;


/**
 * @Description 还款订单查询
 * @Author : zyf
 * @Date : 2021/11/23 17:32
 * @Version : 1.0
 */
@Data
@ApiModel(value = "还款订单查询响应业务参数")
public class QueryRepayOrderRespDto extends ApiRespContentDto {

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
	 * 业务渠道
	 */
	@ApiModelProperty(value="业务渠道")
	private String bizChannel;

	/**
	 * 业务场景
	 */
	@ApiModelProperty(value="业务场景")
	private String bizScenes;

	/**
	 * ip及其他设备信息
	 */
	@ApiModelProperty(value="ip及其他设备信息")
	private Object devcInfo;

	/**
	 * 返回地址
	 */
	@ApiModelProperty(value="返回地址")
	private String returnUrl;

	/**
	 * 中断地址
	 */
	@ApiModelProperty(value="中断地址")
	private String quitUrl;

	/**
	 * 通知地址
	 */
	@ApiModelProperty(value="通知地址")
	private String notifyUrl;

	/**
	 * 客户编号
	 */
	@ApiModelProperty(value="客户编号")
	private String customerId;

	/**
	 * 客户名称
	 */
	@ApiModelProperty(value="客户名称")
	private String customerName;

	/**
	 * 订单信息
	 */
	@ApiModelProperty(value="订单信息")
	private QueryRepayOrderRespOrderInfoDto orderInfo;


}
