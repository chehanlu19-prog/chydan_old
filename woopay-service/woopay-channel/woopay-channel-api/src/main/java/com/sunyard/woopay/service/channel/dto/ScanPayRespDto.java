package com.sunyard.woopay.service.channel.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 扫码支付应答DTO
 * @Author zhangxin
 * @Date 2018/6/25 15:45
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScanPayRespDto implements PayRespDto {
    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 订单金额
     */
    private BigDecimal ordAmt;

    /**
     * 二维码链接
     */
    private String codeUrl;

    /**
     * 二维码图片（银联条码支付前置）
     */
    private String codeImgUrl;

}
