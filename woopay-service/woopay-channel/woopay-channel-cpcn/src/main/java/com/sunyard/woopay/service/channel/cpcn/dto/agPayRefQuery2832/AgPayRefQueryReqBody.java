package com.sunyard.woopay.service.channel.cpcn.dto.agPayRefQuery2832;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合退款查询请求参数体
 * @date 2021-07-30 14:41:23
 * @Version 1.0
 */
@Data
public class AgPayRefQueryReqBody {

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
	 * 原支付交易时间，格式：yyyyMMdd;
	 * 不上送只支持一年之内的支付交易退款
	 */
	@XStreamAlias("SourceTxTime")
	private String sourceTxTime;
}
