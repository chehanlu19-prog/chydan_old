package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentResult;
import com.sunyard.woopay.service.account.dto.provide.BaseRespDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 合并支付担保下单响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class CombinedGuaranteeDepositProvideRespDto extends BaseRespDto {

    /**
     * 请求订单号（平台）
     */
    private String reqOrderId;

    /**
     * 账户系统返回单号
     */
    private String refBackOrderId;

    /**
     * 交易状态（处理中; 成功; 失败; 部分成功/失败）
     */
    private String status;

    /**
     * 审核失败参数
     */
    private String failParam;

    /**
     * 审核失败驳回原因
     */
    private String failReason;

    /**
     * 充值结果明细
     */
    private List<GuaranteePaymentResult> guaranteePaymentResults;
}
