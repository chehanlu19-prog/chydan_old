package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description APP支付应答DTO
 * @Author daoq.c
 * @Date 2018/6/26 14:45
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppPayRespDto {

    /**
     * 支付宝(微信)订单号 outTradeNo
     */
    private String chnOrdId;

    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 支付交易信息
     */
    private String payInfo;

    private String status;

    /**
     * 授权码
     */
    private String authCode;

    /**
     * 分账模式：
     * 10=不分帐
     * 20=按比例分账
     * 30=按金额分账
     * 注:只有当机构配置中 splitFlag=20（支持分账结
     * 算）才展示该节点
     */
    private String splitType;

    /**
     * 分账结果
     */
    private String splitResult;

    /**
     * 失效时间(yyyyMMddHHmmss)
     */
    private String expireTime;

    /**
     * 支付平台收到银行通知时间,格 式::yyyyMMddHHmmssSSS
     */
    private String BankTxTime;

    /**
     * 响应码
     */
    private String responseCode;

    private BigDecimal ordAmt;

    private String message;


}
