package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 订单查询应答DTO
 * @Author zhulei
 * @Date 2018/6/26 14:18
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderQueryRespDto {

    private String payOrdId; // 支付订单号
    private String chnOrdId; // 渠道订单号
    private BigDecimal ordAmt; //订单金额
    private String chnDate; // 渠道支付日期
    private String txnStatus;// 交易状态
    private String userId; //买家账号

    private String bankID;
    private BigDecimal refundAmount;
    private String bankNotificationTime;
    private String payerAccountName;
    private String payerAccountNumber;
    private String payerBranchName;
    private String payerProvince;
    private String payerCity;
    private String bankTraceNo;
    private String orderType;
    private String cardType;
    private BigDecimal payerFee;
    //跳转支付查询
    private String splitType;
    private String splitResult;
    private BigDecimal balance;
    private BigDecimal couponAmount;

}
