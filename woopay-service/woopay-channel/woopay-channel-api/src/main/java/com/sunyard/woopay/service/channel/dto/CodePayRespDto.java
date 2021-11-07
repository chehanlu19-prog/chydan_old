package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 条码支付应答DTO
 * @Author zhulei
 * @Date 2018/6/26 14:45
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CodePayRespDto {
    // 必选项

    /**
     * 买家在支付的用户ID
     */
    private String buyerUserId;

    /**
     * 支付宝(微信)订单号 outTradeNo
     */
    private String chnOrdId;

    /**
     * 订单金额
     */
    private BigDecimal ordAmt;

    /**
     * 支付订单号
     */
    private String payOrdId;



}
