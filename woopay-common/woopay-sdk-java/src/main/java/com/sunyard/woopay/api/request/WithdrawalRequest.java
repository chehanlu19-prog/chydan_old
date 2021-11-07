package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.WithdrawalResponse;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 二级商户提现请求参数
 * @date 2021-05-21 09:46:45
 * @Version 1.0
 */
@Data
public class WithdrawalRequest implements WoopayRequestContent<WithdrawalResponse> {

	/**
	 * 提现请求订单号
	 */
	private String reqWithdrawalsId;

	/**
	 * 业务系统用户
	 */
	private String bizUsrId;

	/**
	 * 提现金额
	 */
	private BigDecimal amount;

	/**
	 * 手续费金额
	 */
	private BigDecimal feeAmount;

	/**
	 * 业务类型（1-提现、2-转账）
	 */
	private String businessType;

	/**
	 * 默认提现到绑定账户( 0-是 1-否)
	 */
	private String useDafultBank;

	/**
	 * 电子账簿ID
	 */
	private String balanceId;
	/**
	 * 银行账户信息
	 */
	private BankAcctInfo bankAcctInfo;

	/**
	 * 手机号
	 */
	private String mobileNumber;

	/**
	 * 自定义参数(JSON)
	 */
	private String metadata;

	@Data
	public static class BankAcctInfo {

		/**
		 * 提现目标银行账号
		 */
		private String bankAcctNo;

		/**
		 * 目标银行账号类型（1-对私银行卡， 2-对公银行账户）
		 */
		private String bankAcctType;

		/**
		 * 开户银行联行号
		 */
		private String bankBranchCode;

		/**
		 * 开户银行编码
		 */
		private String bankCode;

		/**
		 * 开户名称
		 */
		private String name;

		/**
		 * 银行附言
		 */
		private String bankMemo;
	}


	@Override
	public String getTxnCode() {
		return "TS0014";
	}

	@Override
	public String getUrl() {
		return "/trade/withdrawal";
	}

	@Override
	public Class<WithdrawalResponse> getResponseClass() {
		return WithdrawalResponse.class;
	}

	@Override
	public void validateParam() {

	}
}
