package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 退款订单查询应答DTO
 * @Author yy
 * @Date 2018/6/26 11:17
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdRfdQueryRespDto {
    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 渠道订单号
     */
    private String chnOrdId;

    /**
     * 退款订单号
     */
    private String refOrdId;

    /**
     * 渠道退款订单号
     */
    private String chnRefOrdId;

    /**
     * 上游渠道退款成功日期
     */
    private String chnDate;

    /**
     * 订单金额
     */
    private String ordAmt;

    /**
     * 退款金额
     */
    private String refAmt;

    /**
     * 退款状态
     */
    private String refStatus;

    private String accountTyp;
    private String paymentAccountName;
    private String paymentAccountNumber;
}
