package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 二级商户提现响应参数
 * @date 2021-05-21 09:47:12
 * @Version 1.0
 */
@Data
public class BalanceQueryResponse extends WoopayResponseContent {

	/**
	 * 电子账簿信息
	 */
	private List<UserBalance> userBalances;

	@Data
	public static class UserBalance{
		/**
		 * 电子账簿 id
		 */
		private String balanceAcctId;

		/**
		 * 业务用户号
		 */
		private String bizUserId;

		/**
		 * 账户系统 id
		 */
		private String accountSysId;

		/**
		 * 账户系统名称
		 */
		private String accountSysName;

		/**
		 * 可用余额
		 */
		private BigDecimal settledAmount;

		/**
		 * 不可用余额
		 */
		private BigDecimal expensingAmount;
	}



}
