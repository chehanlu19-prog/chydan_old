package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 订单查询请求DTO
 * @Author zhulei
 * @Date 2018/6/26 14:16
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderQueryReqDto extends CommonReqDto {

    /**
     * 支付订单号
     */
    private String payOrdId;
    private String bizType;

    /**
     * 交易日期
     */
    private String txnDate;

}
