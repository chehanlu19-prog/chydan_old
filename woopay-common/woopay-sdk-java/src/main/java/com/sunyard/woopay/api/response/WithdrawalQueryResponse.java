package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 提现查询接口响应参数
 * @date 2021-05-21 09:29:11
 * @Version 1.0
 */
@Data
public class WithdrawalQueryResponse extends WoopayResponseContent {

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
	private BigDecimal amount;

	/**
	 * 交易状态
	 */
	private String status;


}
