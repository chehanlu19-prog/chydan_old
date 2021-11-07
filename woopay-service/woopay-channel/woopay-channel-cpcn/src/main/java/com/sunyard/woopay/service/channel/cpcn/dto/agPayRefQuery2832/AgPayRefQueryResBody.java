package com.sunyard.woopay.service.channel.cpcn.dto.agPayRefQuery2832;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合退款查询响应参数体
 * @date 2021-07-30 14:43:05
 * @Version 1.0
 */
@Data
public class AgPayRefQueryResBody {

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
	 * 退款金额，单位：分
	 */
	@XStreamAlias("Amount")
	private long amount;

	/**
	 * 退款状态
	 * 10=已经受理
	 * 20=退款失败
	 * 30=正在退款
	 * 40=已经执行(已经发送转账指令)
	 */
	@XStreamAlias("Status")
	private String status;

	/**
	 * 备注
	 */
	@XStreamAlias("Remark")
	private String remark;

}
