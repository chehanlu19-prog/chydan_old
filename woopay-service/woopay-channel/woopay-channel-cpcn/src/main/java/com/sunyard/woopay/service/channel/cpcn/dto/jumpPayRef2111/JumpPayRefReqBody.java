package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRef2111;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author hwx
 * @program: woopay
 * @description: 跳转支付退款参数体
 */
@Data
public class JumpPayRefReqBody {

	/**
	 * 机构编号
	 */
	@XStreamAlias("InstitutionID")
	private String institutionID;

	/**
	 * 退款交易流水号
	 */
	@XStreamAlias("RefundNo")
	private String refundNo;

	/**
	 * 原支付交易流水号
	 */
	@XStreamAlias("PaymentNo")
	private String paymentNo;

	/**
	 * 订单金额
	 */
	@XStreamAlias("Amount")
	private long amount;

	/**
	 * 退款结算标识
	 */
	@XStreamAlias("SettlementFlag")
	private String settlementFlag;

	/**
	 * 备注
	 */
	@XStreamAlias("Remark")
	private String remark;

	/**
	 * 原支付交易时间，格式：yyyyMMdd；
	 * 不上送只支持一年之内的支付交易查询
	 */
	@XStreamAlias("SourceTxTime")
	private String sourceTxTime;
}
