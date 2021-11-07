package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 二级商户提现响应参数
 * @date 2021-05-21 09:47:12
 * @Version 1.0
 */
@Data
public class WithdrawalResponse extends WoopayResponseContent {

	/**
	 * 业务系统请求订单号
	 */
	private String reqWithdrawalsId;

	/**
	 * 平台记账订单号
	 */
	private String withdrawalsId;

	/**
	 * 提现金额
	 */
	private String amount;

	/**
	 * 交易状态
	 */
	private String status;

}
