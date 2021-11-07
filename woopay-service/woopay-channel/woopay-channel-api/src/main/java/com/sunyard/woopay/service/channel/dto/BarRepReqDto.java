package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 退款请求DTO
 * @Author caodaoqiang
 * @Date 2018/6/26 14:16
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BarRepReqDto extends CommonReqDto{

    /**
     * 支付订单号
     */
    private String payOrdId;

    /**
     * 退款订单号
     */
    private String refOrdId;

    /**
     * 退款金额
     */
    private BigDecimal refAmt;

    /**
     * 订单金额
     */
    private BigDecimal ordAmt;

    /**
     * 退款操作员
     */
    private String operator;
    // 新增字段
    /**
     * 终端IP
     */
    //    private String terminalIp;
}
