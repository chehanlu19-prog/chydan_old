package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 【银联】JS支付请求DTO
 * @Author caodaoqiang
 * @Date 2018/6/25 17:25
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JsPayReqDto extends CommonReqDto{

    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 银联userId
     */
    private String userId;

    /**
     * 用户的外网ip（需要与访问银联支付页面的ip一致，银联会进行校验）
     */
//    private String customerIp;

    /**
     * 订单金额
     */
    private BigDecimal ordAmt;

    /**
     * 终端IP
     */
    //    private String terminalIp;

    /**
     * 订单标题
     */
    private String subject;

    /**
     * 等待时间
     *
     */
    private String waitTime;
}