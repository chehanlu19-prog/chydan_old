/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.credit.dto.command;

import com.sunyard.woopay.common.core.constant.enums.credit.DepositTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 保证金资方流水表
 *
 * @author pigx code generator
 * @date 2022-04-28 10:32:42
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CrDepositFunderFlowCommand {


	/**
	 * 资方id
	 */

	private String funderId;

	/**
	 * 资方名称
	 */
	private String funderName;

	/**
	 * 操作者 默认系统
	 */
	private String operator;

	/**
	 * 变动发生时间
	 */
	private LocalDateTime changedTime;

	/**
	 * 通知类型，1-冻结 2-逾期抵扣 3-收买撤销抵扣 4-解冻 5-充值
	 */
	private String noticeType;

	/**
	 * 当前保证金比例
	 */
	private BigDecimal depositRatio;


	/**
	 * 保证金可用金额
	 */
	private BigDecimal usableAmt;

	/**
	 * 保证金冻结余额
	 */
	private BigDecimal frozenAmt;

	/**
	 * 可用余额变动的金额，带负号表示减少，无符号表示增多
	 */
	private BigDecimal changeUsableAmt;

	/**
	 * 冻结金额变动的金额，带负号表示减少，无符号表示增多
	 */
	private BigDecimal changeFrozenAmt;

	/**
	 * 订单号
	 */
	private String orderId;

	/**
	 * 还款计划列表
	 */

	private Object repayPlanList;

	/**
	 * 备注
	 */
	private String remark;


	/**
	 * 计算金额： 如果是借款申请，则可用余额减amt，冻结余额加amt，可用变动金额-amt，冻结变动金额+amt；
	 * 如果是借款申请取消，则可用余额加amt，冻结余额减amt，可用变动金额+amt，冻结变动金额-amt;
	 * 如果是还款，则可用余额加amt,冻结-amt，可用变动金额+amt，冻结变动-amt;
	 * 如果是退款，则可用余额加amt，冻结余额减amt，可用变动金额+amt，冻结变动金额-amt;
	 */
	public void caleAmt(String changeType, BigDecimal amt) {
		switch (DepositTypeEnum.get(changeType)) {
			case BORROW:
				this.setUsableAmt(this.getUsableAmt().subtract(amt));
				this.setFrozenAmt(this.getFrozenAmt().add(amt));
				this.setChangeUsableAmt(BigDecimal.ZERO.subtract(amt));
				this.setChangeFrozenAmt(BigDecimal.ZERO.add(amt));
				break;
			case BORROW_CANCEL:
			case REPAY:
			case REFUND:
				this.setUsableAmt(this.getUsableAmt().add(amt));
				this.setFrozenAmt(this.getFrozenAmt().subtract(amt));
				this.setChangeUsableAmt(BigDecimal.ZERO.add(amt));
				this.setChangeFrozenAmt(BigDecimal.ZERO.subtract(amt));
				break;
			default:
		}

	}

}
