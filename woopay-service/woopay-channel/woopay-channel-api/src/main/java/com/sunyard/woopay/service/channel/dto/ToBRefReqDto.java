package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/7/8 10:15
 */
@Data
public class ToBRefReqDto extends CommonReqDto {

	/**
	 * 退款交易流水号
	 */
	private String serialNumber;

	/**
	 * 支付流水号
	 */
	private String paymentNo;

	/**
	 * 原支付交易时间
	 */
	private String sourceTxTime;

	/**
	 * 退款金额
	 */
	private BigDecimal amount;
}
