package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 【银联】JS支付应答DTO
 * @Author caodaoqiang
 * @Date 2018/6/26 14:45
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JsPayRespDto {

    /**
     * 银联支付页面
     */
    private String payUrl;

    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 订单金额
     */
    private BigDecimal ordAmt;

}
