package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @author zyf
 * @program: woopay
 * @description: 支付订单预创建-订单信息
 * @date 2021-11-22 11:09:01
 */
@Data
public class PrecreatePayOrderReqOrderInfoDto {

    /**
     * 订单标题
     */
    private String subject;

    /**
     * 商户编号
     */
    private String merchantId;

    /**
     * 收款账簿号
     */
    private String inAcctNo;

    /**
     * 订单总金额
     */
    private String sumAmt;

    /**
     * 禁用分期标识
     */
    private String disableStg;
}
