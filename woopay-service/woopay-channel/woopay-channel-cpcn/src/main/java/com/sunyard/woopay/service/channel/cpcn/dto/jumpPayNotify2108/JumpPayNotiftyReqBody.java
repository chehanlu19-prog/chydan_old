package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayNotify2108;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 跳转支付状态变更通知请求参数体
 * @date 2021-07-30 14:47:29
 * @Version 1.0
 */
@Data
public class JumpPayNotiftyReqBody {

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
	 * 状态：
	 * 20=支付成功
	 * 30=支付失败
	 * 40=订单已关闭
	 */
	@XStreamAlias("Status")
	private String status;

	/**
	 * 支付账户类型：
	 * 00=未知
	 * 10=借记卡
	 * 20=信用卡
	 * 30=余额
	 */
	@XStreamAlias("CardType")
	private String cardType;

	/**
	 * 支付金额，单位：分
	 */
	@XStreamAlias("Amount")
	private long amount;

	/**
	 * 优惠金额
	 */
	@XStreamAlias("CouponAmount")
	private long couponAmount;

	/**
	 * 手续费
	 */
	@XStreamAlias("PayerFee")
	private long payerFee;

	@XStreamAlias("SplitType")
	private String splitType;

	@XStreamAlias("SplitResult")
	private String splitResult;

	/**
	 * 支付平台收到银行通知时间, 格式::yyyyMMddHHmmssSSS
	 */
	@XStreamAlias("BankTxTime")
	private String bankTxTime;

	@XStreamAlias("TraceNo")
	private String traceNo;


}
