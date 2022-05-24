package com.sunyard.woopay.credit.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/5/18 17:07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DepositDTO {

	/**
	 * 订单id
	 */
	private String orderId;
	/**
	 * 类型：00-借款请求，01-借款取消，02-还款， 03-退款：
	 * DepositTypeEnum
	 */
	private String changeType;

	/**
	 * 通知类型，1-冻结 2-逾期抵扣 3-收买撤销抵扣 4-解冻 5-充值 6-收买撤销解冻'
	 */
	private String noticeType;

	private BigDecimal usableAmt;

	private BigDecimal frozenAmt;

	/**
	 * 可用余额变动的金额，带负号表示减少，无符号表示增多
	 */
	private BigDecimal changeUsableAmt;

	/**
	 * 冻结金额变动的金额，带负号表示减少，无符号表示增多
	 */
	private BigDecimal changeFrozenAmt;

	private BigDecimal amt;

	/**
	 * 还款计划列表
	 */
	private List<String> repaymentPlan;


	private BigDecimal depositRatio;

	private String funderId;

	private String funderName;

	/**
	 * 变动发生时间
	 */
	private LocalDateTime changedTime;
}
