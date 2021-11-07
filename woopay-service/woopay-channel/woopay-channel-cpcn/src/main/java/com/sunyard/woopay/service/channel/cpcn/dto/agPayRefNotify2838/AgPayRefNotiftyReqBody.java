package com.sunyard.woopay.service.channel.cpcn.dto.agPayRefNotify2838;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付退款通知请求参数体
 * @date 2021-07-30 14:47:29
 * @Version 1.0
 */
@Data
public class AgPayRefNotiftyReqBody {

	/**
	 * 机构编号
	 */
	@XStreamAlias("InstitutionID")
	private String institutionID;

	/**
	 * 原退款交易流水号
	 */
	@XStreamAlias("SerialNumber")
	private String serialNumber;


	/**
	 * 支付订单号
	 */
	@XStreamAlias("PaymentNo")
	private String paymentNo;


	/**
	 * 支付金额，单位：分
	 */
	@XStreamAlias("Amount")
	private long amount;


	/**
	 * 20=退款失败(结算金额小于退款金额)
	 * 40=已经执行(已经发送转账指令)
	 */
	@XStreamAlias("Status")
	private String status;


	/**
	 * 退款（转账）时间,格式:yyyyMMddHHmmss
	 */
	@XStreamAlias("RefundTime")
	private String rfundTime;


}
