package com.sunyard.woopay.service.channel.cpcn.dto.agPayClose2841;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付支付订单关闭请求参数体
 * @date 2021-07-30 14:53:14
 * @Version 1.0
 */
@Data
public class AgPayCloseReqBody {

	/**
	 * 机构编号
	 */
	@XStreamAlias("InstitutionID")
	private String institutionID;

	/**
	 * 关单请求流水号
	 */
	@XStreamAlias("CloseNo")
	private String closeNo;

	/**
	 * 支付交易流水号
	 */
	@XStreamAlias("PaymentNo")
	private String paymentNo;

	/**
	 * 原支付交易时间 格式：yyyyMMdd;
	 * 不上送只支持一年之内的支付交易关单
	 */
	@XStreamAlias("SourceTxTime")
	private String sourceTxTime;


}
