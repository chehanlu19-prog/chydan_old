package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.provide.BaseRespDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 退款查询响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class RefundQueryProvideRespDto extends BaseRespDto {

    /**
     * 平台退款订单号
     */
    @ApiModelProperty(value = "平台退款订单号")
    private String refundId;

    /**
     * 账户渠道退款流水号
     */
    @ApiModelProperty(value = "账户渠道退款流水号")
    private String backRefundId;


    /**
     * 账户渠道交易流水号
     */
    @ApiModelProperty(value = "账户渠道交易流水号")
    private String refBackId;

    /**
     * 平台交易流水号
     */
    @ApiModelProperty(value = "原始平台交易流水号")
    private String srcTransId;

    /**
     * 原始付款电子账簿 ID
     */
    @ApiModelProperty(value = "原始付款电子账簿 ID")
    private String refPayBalanceAcctId;

    /**
     * 原始收款电子账簿 ID
     */
    @ApiModelProperty(value = "原始收款电子账簿 ID")
    private String refRecvBalanceAcctId;

    /**
     * 退款金额
     */
    @ApiModelProperty(value = "退款金额")
    private BigDecimal amount;

    /**
     * 退款状态
     */
    @ApiModelProperty(value = "退款状态")
    private String status;

    /**
     * 审核失败参数
     */
    @ApiModelProperty(value = "审核失败参数")
    private String failParam;

    /**
     * 审核失败驳回原因
     */
    @ApiModelProperty(value = "审核失败驳回原因")
    private String failReason;
}
