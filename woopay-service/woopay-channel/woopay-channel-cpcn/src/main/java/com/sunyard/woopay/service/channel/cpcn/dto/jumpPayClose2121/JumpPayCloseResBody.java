package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayClose2121;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 跳转支付关单响应参数体
 * @date 2021-07-30 14:43:05
 * @Version 1.0
 */
@Data
public class JumpPayCloseResBody {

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
	 状态：
	 10=成功
	 20=失败
	 */
	@XStreamAlias("Status")
	private String status;

}
