package com.sunyard.woopay.service.order.dto;

import com.sunyard.woopay.common.core.dto.Validate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/19 10:46
 * @Version : 1.0
 */
@Data
@ApiModel(value = "收银台初始化响应业务参数")
public class CashierResp implements Validate {
	/**
	 * 系统订单号
	 */
	@ApiModelProperty(value="系统订单号")
	private String ordLogId;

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
	private List<Map<String,String>> payChannel;

	/**
	 * 应用类型
	 */
	@ApiModelProperty(value="应用类型")
	private String appType;

	/**
	 * 业务类型
	 */
	@ApiModelProperty(value="业务类型")
	private String bizType;

	/**
	 * 支付超时时间 单位（分钟）
	 */
	@ApiModelProperty(value="支付超时时间 单位（分钟）")
	private String overTime;

	/**
	 * 失效时间
	 */
	@ApiModelProperty(value="失效时间")
	private String expirTime;

	/**
	 * 剩余时间:时间戳格式
	 */
	@ApiModelProperty(value="剩余时间:时间戳格式")
	private int surplusTime;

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

	@Override
	public void validateParam() {

	}
}
