package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 订单退款响应参数
 * @date 2021-03-31 19:13:18
 * @Version 1.0
 */
@Data
public class OrderRefundResponse extends WoopayResponseContent {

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
	 * 请求退款订单号
	 */
	private String reqRefOrdId;

	/**
	 * 退款订单号
	 */
	private String refOrdId;
	/**
	 * 退款创建时间 yyyy-MM-dd HH:mm:ss
	 */
	private String createTime;
	/**
	 * 退款金额
	 */
	private BigDecimal refAmt;
	/**
	 * 退款交易状态
	 */
	private String refStatus;
}
