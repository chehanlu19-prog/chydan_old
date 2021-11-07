package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseRespDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 用户进件响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class GuaranteeConfirmProvideRespDto extends BaseRespDto {

    /**
     * 请求订单号（平台）
     */
    private String confirmId;

    /**
     * 账户系统返回单号
     */
    private String refBackConfirmId;

    /**
     * 确认单号（合并支付担保确认系统订单号）
     */
    private String confirmOrderId;

    /**
     * 确认收货金额
     */
    private BigDecimal amount;

    /**
     * 交易状态
     */
    private String status;

    /**
     * 审核失败驳回原因
     */
    private String reason;

    /**
     * 扩展字段
     */
    private Extra extendParams;
}
