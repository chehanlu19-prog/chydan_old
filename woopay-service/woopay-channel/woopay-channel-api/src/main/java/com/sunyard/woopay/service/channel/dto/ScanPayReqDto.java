package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 扫码支付请求DTO
 * @Author zhangxin
 * @Date 2018/6/25 15:45
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScanPayReqDto extends CommonReqDto{

    /**
     * 订单金额
     */
    private BigDecimal ordAmt;

    /**
     * 请求订单号
     */
    private String payOrdId;

    /**
     * 订单标题
     */
    private String subject;

    /**
     * 超时时间
     */
    private int outTime;


}