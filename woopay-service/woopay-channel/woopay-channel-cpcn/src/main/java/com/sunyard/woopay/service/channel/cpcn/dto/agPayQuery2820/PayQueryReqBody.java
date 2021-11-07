package com.sunyard.woopay.service.channel.cpcn.dto.agPayQuery2820;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 支付查询请求参数体
 * @date 2021-07-29 19:53:17
 * @Version 1.0
 */
@Data
public class PayQueryReqBody {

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
	 * 原支付交易时间，格式：yyyyMMdd;
	 * 不上送只支持一年之内的支付交易查询
	 */
	@XStreamAlias("SourceTxTime")
	private String sourceTxTime;

}
