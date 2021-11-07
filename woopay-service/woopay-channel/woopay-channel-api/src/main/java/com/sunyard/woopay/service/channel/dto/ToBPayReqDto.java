package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/7/8 9:17
 */
@Data
public class ToBPayReqDto extends CommonReqDto {
	/**
	 * 支付流水号
	 */
	private String paymentNo;

	/**
	 * 订单金额
	 */
	private BigDecimal amount;

	/**
	 * 付款人注册ID 可选
	 */
	private String payerID;

	/**
	 * 付款方名称 可选
	 */
	private String payerName;

	/**
	 * 分账模式 10=不分账
	 */
	private String splitType;

	/**
	 * 结算标识 0001
	 */
	private String settlementFlag;

	/**
	 * 资金用途 可选
	 */
	private String usage;

	/**
	 * 备注 可选
	 */
	private String remark;

	/**
	 * 默认模板做为用户自定义信息
	 */
	private String note;

	/**
	 * 接收成功通知的URL页面
	 */
	private String notificationURL;
}
