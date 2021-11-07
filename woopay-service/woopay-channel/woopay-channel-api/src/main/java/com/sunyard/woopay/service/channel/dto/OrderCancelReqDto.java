package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 撤销请求DTO
 * @Author caodaoqiang
 * @Date 2018/6/26 14:16
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCancelReqDto extends CommonReqDto{

    /**
     * 支付订单号
     */
    private String payOrdId;
    /**
     * 渠道订单号
     */
    private String chnOrdId;
}
