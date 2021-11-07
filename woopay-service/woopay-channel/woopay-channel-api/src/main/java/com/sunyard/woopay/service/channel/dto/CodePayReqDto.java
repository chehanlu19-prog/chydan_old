package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 条码支付请求DTO
 * @Author zhulei
 * @Date 2018/6/26 14:45
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CodePayReqDto  extends CommonReqDto {

    /**
     * 订单标题
     */
    private String subject;

    /**
     * 支付场景 条码支付，取值：bar_code  声波支付，取值：wave_code
     */
    private String scene;

    /**
     * 支付授权码
     */
    private String authCode;

    /**
     * 超时时间
     */
    private int outTime;

    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 订单金额
     */
    private BigDecimal ordAmt;

    // 微信新增字段
    /**
     * 终端IP
     */
    //    private String terminalIp;

    /**
     * 等待时间
     *
     */
    private String waitTime;
}