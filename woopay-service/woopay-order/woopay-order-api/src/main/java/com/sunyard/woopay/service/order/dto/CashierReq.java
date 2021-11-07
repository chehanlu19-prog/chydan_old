package com.sunyard.woopay.service.order.dto;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "收银台初始化请求业务参数")
public class CashierReq implements BaseReqContentDto {

	/**
	 * 系统订单号
	 */
	@ApiModelProperty(value="系统订单号")
	private String ordLogId;

	/**
	 * 业务系统
	 */
	@ApiModelProperty(value="业务系统")
	private String bizSysId;
	/**
	 * 订单标题
	 */
	@ApiModelProperty(value="订单标题")
	private String subject;

	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal totalAmt;

	/**
	 * 支付渠道类型 A-支付宝 B-微信 C-其他
	 */
	@ApiModelProperty(value="支付渠道类型 A-支付宝 B-微信 C-其他")
	private List<String> payChannel;

	/**
	 * 业务类型
	 */
	@ApiModelProperty(value="业务类型")
	private String bizType;

	/**
	 * 应用类型
	 */
	@ApiModelProperty(value="应用类型")
	private String appType;

	/**
	 * 支付超时时间 单位（分钟）
	 */
	@ApiModelProperty(value="支付超时时间  单位（分钟）")
	private String overTime;


	@Override
	public void validateParam() {

	}
}
