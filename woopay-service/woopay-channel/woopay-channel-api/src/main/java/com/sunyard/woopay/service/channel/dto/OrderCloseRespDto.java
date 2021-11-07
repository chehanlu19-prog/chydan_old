package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 关闭订单应答DTO
 * @Author caodaoqiang
 * @Date 2018/6/26 14:18
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCloseRespDto {

    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 渠道订单号
     */
    private String chnOrdId;

    /**
     * 关单流水号
     */
    private String closeNo;

}
