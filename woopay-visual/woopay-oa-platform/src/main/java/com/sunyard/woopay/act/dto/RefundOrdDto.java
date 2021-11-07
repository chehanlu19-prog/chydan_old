package com.sunyard.woopay.act.dto;

import lombok.Data;

@Data
public class RefundOrdDto {
    /**
     * 商户订单号
     */
    private String mchOrdId;

    //退款金额
    private String refAmt;

    private String reason;

    private Object sellerId;

    private String mchPayOrdId;

    private String reqRefOrdId;

    private String type;

    private String bizSysId;

    private String operator;

}
