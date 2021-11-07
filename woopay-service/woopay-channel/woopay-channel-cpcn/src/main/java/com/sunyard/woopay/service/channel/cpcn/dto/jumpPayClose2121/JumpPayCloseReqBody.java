package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayClose2121;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author hwx
 * @program: woopay
 * @description: 跳转支付关单参数体
 */
@Data
public class JumpPayCloseReqBody {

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
	 * 关单流水号
	 */
	@XStreamAlias("CloseNo")
	private String closeNo;

	/**
	 * 关单类型
	 */
	@XStreamAlias("CloseType")
	private String closeType;

	/**
     * 原支付交易时间，格式：yyyyMMdd；
	 * 不上送只支持一年之内的支付交易查询
	 */
	@XStreamAlias("SourceTxTime")
	private String sourceTxTime;
}
