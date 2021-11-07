package com.sunyard.woopay.service.account.dto.issue.trade;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 提现交易查询响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Data
public class WithdrawalsQueryIssueRespDto {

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
     * 交易状态（I-未知 S-成功 F-失败）
     */
    private String status;
}
