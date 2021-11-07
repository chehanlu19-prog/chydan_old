package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 退款订单查询响应参数
 * @date 2021-04-01 15:21:27
 * @Version 1.0
 */
@Data
public class RefundOrderQueryResponse extends WoopayResponseContent {

	/**
	 * 请求退款订单号
	 */
	private String reqOrdId;

	/**
	 * 退款订单号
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
	 * 退款状态:
	 *
	 * I-已受理
	 * S-成功
	 * F-失败
	 */
	private String refundStatus;

}
