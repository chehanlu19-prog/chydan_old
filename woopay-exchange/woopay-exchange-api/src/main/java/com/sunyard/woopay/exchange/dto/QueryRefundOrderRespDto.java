package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;


/**
 * @Description 退款订单查询
 * @Author : zyf
 * @Date : 2021/11/25 10:14
 * @Version : 1.0
 */
@Data
@ApiModel(value = "退款订单查询响应业务参数")
public class QueryRefundOrderRespDto extends ApiRespContentDto {

	/**
	 * 外部退款订单号
	 */
	@ApiModelProperty(value="外部退款订单号")
	private String outRfndOrdId;

	/**
	 * 平台退款订单号
	 */
	@ApiModelProperty(value="平台退款订单号")
	private String rfndOrdId;

	/**
	 * 来源
	 */
	@ApiModelProperty(value="来源")
	private String source;

	/**
	 * 操作者编号
	 */
	@ApiModelProperty(value="操作者编号")
	private String operatorId;

	/**
	 * 操作者名称
	 */
	@ApiModelProperty(value="操作者名称")
	private String operatorName;

	/**
	 * 退款原因
	 */
	@ApiModelProperty(value="退款原因")
	private String reason;

	/**
	 * 退款订单创建时间
	 */
	@ApiModelProperty(value="退款订单创建时间")
	private String createdTime;

	/**
	 * 用户实际已支付金额
	 */
	@ApiModelProperty(value="用户实际已支付金额")
	private String customerPayAmt;

	/**
	 * 用户实际已退款金额
	 */
	@ApiModelProperty(value="用户实际已退款金额")
	private String customerRefundedAmt;

	/**
	 * 商家退款金额
	 */
	@ApiModelProperty(value="商家退款金额")
	private String applyAmt;

	/**
	 * 已完成商家退款金额
	 */
	@ApiModelProperty(value="已完成商家退款金额")
	private String refundedAmt;

	/**
	 * 退款完成时间
	 */
	@ApiModelProperty(value="退款完成时间")
	private String finishedTime;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String orderStatus;

	/**
	 * 账单日期
	 */
	@ApiModelProperty(value="账单日期")
	private String billDate;
}
