package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 订单关闭请求DTO
 * @Author caodaoqiang
 * @Date 2018/6/26 14:16
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCloseReqDto extends CommonReqDto {

    /**
     * 支付订单号
     */
    private String payOrdId;
}
