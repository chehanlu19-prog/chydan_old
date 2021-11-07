package com.sunyard.woopay.service.channel.cpcn.dto.agPayClose2841;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付支付订单关闭响应参数体
 * @date 2021-07-30 14:55:01
 * @Version 1.0
 */
@Data
public class AgPayCloseResBody {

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
	 * 状态
	 */
	@XStreamAlias("Status")
	private String status;

	/**
	 * 响应代码
	 *
	 */
	@XStreamAlias("ResponseCode")
	private String responseCode;

	/**
	 * 响应消息
	 */
	@XStreamAlias("ResponseMessage")
	private String responseMessage;
}
