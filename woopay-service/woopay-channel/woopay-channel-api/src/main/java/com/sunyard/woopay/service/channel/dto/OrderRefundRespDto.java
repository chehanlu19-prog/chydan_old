package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 退款应答DTO
 * @Author caodaoqiang
 * @Date 2018/6/26 14:18
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRefundRespDto {

    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 退款订单号
     */
    private String refOrdId;

    /**
     * 渠道退款订单号
     */
    private String chnRefOrdId;
    /**
     * 退款结果
     */
    private String refundStatus;
}
