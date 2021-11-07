package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 对账单下载请求DTO
 * @Author caodaoqiang
 * @Date 2019/3/15 14:16
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DownloadBillreqDto extends CommonReqDto{

    /**
     * 对账单日期
     */
    private  String billDate;

    /**
     * 账单类型
     * ALL，返回当日所有订单信息，默认值
     * SUCCESS，返回当日成功支付的订单
     * REFUND，返回当日退款订单
     * RECHARGE_REFUND，返回当日充值退款订单（相比其他对账单多一栏“返还手续费”）
     */
    private String billType;

    /**
     * 是否压缩  固定值：GZIP
     */
    private String tarType;

}
