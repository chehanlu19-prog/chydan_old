package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 支付充值请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class DepositsProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号
     */
    private String reqOrderId;

    /**
     * 电子账簿ID
     */
    private String balanceId;

    /**
     * 充值类型
     */
    private String depositType;

    /**
     * 充值金额
     */
    private BigDecimal amount;

    /**
     * 支付类型
     */
    private String gateBankId;

    /**
     * 支付通道订单号
     */
    private String backSeqId;

    /**
     * 支付通道支付成功时间
     */
    private String backSeqTime;

    /**
     * 扩展字段
     */
    private Extra extra;

    /**
     * 自定义参数
     */
    private String metadata;

}
