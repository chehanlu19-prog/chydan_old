package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentParam;
import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 合并支付担保下单请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class CombinedGuaranteeDepositProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号
     */
    private String reqOrderId;

    /**
     * 充值类型
     */
    private String depositType;

    /**
     * 记账总金额
     */
    private BigDecimal totalAmount;

    /**
     * 支付类型（网关银行）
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
     * 合单支付担保下单
     */
    private List<GuaranteePaymentParam> guaranteePaymentParams;
}
