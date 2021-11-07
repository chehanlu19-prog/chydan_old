package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.BankAccount;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/7/8 10:15
 */
@Data
public class ToBRefQueryResDto {
	/**
	 * 机构编号
	 */
	private String orgId;

	/**
	 *  退款交易流水号
	 */
	private String serialNumber;

	/**
	 * 原支付交易流水号
	 */
	private String paymentNo;

	/**
	 * 支付金额，单位：分
	 */
	private BigDecimal amount;

	/**
	 * 备注
	 */
	private String remark;

	/**
	 * 账户类型：
	 * 11=个人账户
	 * 12=企业账户
	 * 20=支付平台账户
	 */
	private String accountTyp;

	/**
	 * 账户名称（支付平台账户）
	 * 当 AccountType=20 时必填
	 */
	private String paymentAccountName;

	/**
	 * 账户号码（支付平台账户）
	 * 当 AccountType=20 时必填
	 */
	private String paymentAccountNumber;

	/**
	 * 收款方在商业银行开立的账户
	 * 当 AccountType=11/12 时必填
	 */
	private BankAccount bankAccount;

	/**
	 * 退款状态
	 * I=已经受理
	 * F=退款失败
	 * P=正在退款
	 * S=已经执行(已经发送转账指令)
	 */
	private String status;
}
