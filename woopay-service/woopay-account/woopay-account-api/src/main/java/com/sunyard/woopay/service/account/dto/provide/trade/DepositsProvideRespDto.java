package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseRespDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 支付充值响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class DepositsProvideRespDto extends BaseRespDto {

    /**
     * 请求订单号
     */
    private String reqOrderId;

    /**
     * 账户渠道订单号
     */
    private String depositId;

    /**
     * 电子账簿ID
     */
    private String balanceAcctId;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 状态
     */
    private String status;

    /**
     * 支付类型
     */
    private String gateBankId;

    /**
     * 支付通道订单号
     */
    private String backSeqId;

    /**
     * 失败原因。
     */
    private String reason;

    /**
     * 备注
     */
    private String remark;

    /**
     * 扩展字段
     */
    private Extra extra;

    /**
     * 自定义参数
     */
    private String metadata;

}
