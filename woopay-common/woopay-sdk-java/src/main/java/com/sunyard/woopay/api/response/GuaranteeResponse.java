package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 担保交易确认响应参数
 * @date 2021-04-01 15:23:34
 * @Version 1.0
 */
@Data
public class GuaranteeResponse  extends WoopayResponseContent {

	/**
	 * 请求订单号
	 */
	private String reqOrdId;
	/**
	 * 支付订单号
	 */
	private String payOrdId;
	/**
	 * 商户订单号
	 */
	private String mchOrdId;
	/**
	 * 商户支付订单号
	 */
	private String mchPayOrdId;
	/**
	 * 确认结算请求流水号
	 */
	private String reqConfirmId;
	/**
	 * 结算金额
	 */
	private BigDecimal settleAmt;


}
