package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseRespDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 合并支付担保确认结果查询
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class CombinedDepositsConfirmQueryProvideRespDto extends BaseRespDto {

    /**
     * 请求订单号（平台）
     */
    private String confirmId;

    /**
     * 合并支付担保下单子订单系统订单号
     */
    private String guaranteeDepositId;

    /**
     * 合并支付担保 确认系统订单 号
     */
    private String combinedDepositConfirmId;

    /**
     * 平台的唯一请求单号 合并支付担保确认系统订 单号对应的平台订单号
     */
    private String outOrderNo;

    /**
     * 确认收货金额
     */
    private BigDecimal amount;

    /**
     * 已退款金额
     */
    private BigDecimal refundedAmount;

    /**
     * 交易状态
     */
    private String status;

    /**
     * 审核失败驳回原因
     */
    private String reason;

    /**
     * 备注
     */
    private String remark;

    /**
     * 扩展字段
     */
    private Extra extra;
}
