package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayQuery2102;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @description: 扫码支付响应体
 */
@Data
public class JumpPayQueryResBody {

	/**
	 * 机构编号
	 */
	@XStreamAlias("InstitutionID")
	private String institutionID;

	/**
	 * 支付交易流水号
	 */
	@XStreamAlias("PaymentNo")
	private String paymentNo;

	/**
	 * 状态
	 */
	@XStreamAlias("Status")
	private String status;

	/**
	 * 分账模式
	 */
	@XStreamAlias("SplitType")
	private String splitType;

	/**
	 * 分账结果
	 */
	@XStreamAlias("SplitResult")
	private String splitResult;

	/**
	 * 支付账户类型
	 */
	@XStreamAlias("CardType")
	private String cardType;

	/**
	 * 支付金额
	 */
	@XStreamAlias("Amount")
	private String amount;

	/**
	 * 可退款金额
	 */
	@XStreamAlias("Balance")
	private String balance;

	/**
	 * 可优惠金额
	 */
	@XStreamAlias("CouponAmount")
	private String CouponAmount;

	/**
	 * 手续费
	 */
	@XStreamAlias("PayerFee")
	private String payerFee;

	/**
	 * 用户id
	 */
	@XStreamAlias("OpenID")
	private String openID;

	/**
	 * 平台订单号
	 */
	@XStreamAlias("TraceNo")
	private String traceNo;

	@XStreamAlias("BankTxTime")
	private String bankTxTime;

}
