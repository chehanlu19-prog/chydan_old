package com.sunyard.woopay.service.channel.cpcn.dto.agQrPayRef2831;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 二维码支付退款请求参数体
 * @date 2021-07-29 20:30:26
 * @Version 1.0
 */
@Data
public class QrPayRefQeqBody {

	/**
	 * 机构编号
	 */
	@XStreamAlias("InstitutionID")
	private String institutionID;

	/**
	 * 退款交易流水号，6-32 位之间
	 */
	@XStreamAlias("SerialNumber")
	private String serialNumber;

	/**
	 * 原支付交易流水号，6-32 位之间
	 */
	@XStreamAlias("PaymentNo")
	private String paymentNo;


	/**
	 * 原支付交易时间，格式：yyyyMMdd;
	 * 不上送只支持一年之内的支付交易退款
	 */
	@XStreamAlias("SourceTxTime")
	private String sourceTxTime;


	/**
	 * 退款金额，单位：分，不能小于等于 0
	 */
	@XStreamAlias("Amount")
	private long amount;


	/**
	 * 退款结算标识分账明细，
	 * 退款标识为优先轧差，机构支付账户补足退款，且
	 * 原交易分账时必填，最多十个，结算标识不可重复。
	 * 如：0001_5000,0002_1000,0003_4000
	 * 总金额是 10000 分，0001 结算标识分账 5000 分，
	 * 0002 结算标识分账 1000 分，0003 结算标识分账
	 * 4000 分。
	 */
	@XStreamAlias("SettlementFlag")
	private String settlementFlag;


	/**
	 * 备注
	 */
	@XStreamAlias("Remark")
	private String remark;


}
