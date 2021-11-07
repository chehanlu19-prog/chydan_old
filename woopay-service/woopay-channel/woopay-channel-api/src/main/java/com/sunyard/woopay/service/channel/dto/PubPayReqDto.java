package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 公众号/服务窗支付请求DTO
 * @Author caodaoqiang
 * @Date 2018/6/25 17:25
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PubPayReqDto extends CommonReqDto{

    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 订单金额
     */
    private BigDecimal ordAmt;

    /**
     * 订单标题
     */
    private String subject;

    /**
     * 买家的支付宝唯一用户号
     */
    private String buyerId;

    /**
     * 订单支付超时时间
     */
    private int outTime;

    /**
     * 微信交易使用字段-终端IP
     */
    private String spbillCreateIp;

    /**
     * 微信交易使用字段-用户标识
     */
    private String openid;

    private String subOpenId;
    private String subAppId;


}
