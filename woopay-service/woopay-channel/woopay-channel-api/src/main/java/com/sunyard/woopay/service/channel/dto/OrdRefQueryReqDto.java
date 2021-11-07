package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 退款订单查询请求DTO
 * @Author yy
 * @Date 2018/6/26 11:16
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdRefQueryReqDto extends CommonReqDto{

    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 渠道订单号
     */
    private String chnOrdId;

    /**
     * 退款订单号
     */
    private String refOrdId;

    /**
     * 渠道退款订单号
     */
    private String chnRefOrdId;

    /**
     * 超时时间
     */
    private String timeOut;

}
