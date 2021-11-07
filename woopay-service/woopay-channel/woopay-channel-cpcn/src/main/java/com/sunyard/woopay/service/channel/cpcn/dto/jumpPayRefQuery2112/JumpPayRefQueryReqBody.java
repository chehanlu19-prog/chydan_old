package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRefQuery2112;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author hwx
 * @program: woopay
 * @description: 跳转支付退款查询参数体
 */
@Data
public class JumpPayRefQueryReqBody {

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
     * 原支付交易时间，格式：yyyyMMdd；
	 * 不上送只支持一年之内的支付交易查询
	 */
	@XStreamAlias("SourceTxTime")
	private String sourceTxTime;
}
