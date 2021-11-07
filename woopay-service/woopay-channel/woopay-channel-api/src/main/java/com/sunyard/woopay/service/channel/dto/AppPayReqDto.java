package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description APP支付请求DTO
 * @Author daoq.c
 * @Date 2018/6/26 14:45
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppPayReqDto extends CommonReqDto {

    private String subject;
    private String body;
    private String payOrdId;
    private BigDecimal ordAmt;
//    private String terminalIp;
    private String openID;
    private String appID;
}