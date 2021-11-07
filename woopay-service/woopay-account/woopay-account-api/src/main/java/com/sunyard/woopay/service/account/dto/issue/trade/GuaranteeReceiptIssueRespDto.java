package com.sunyard.woopay.service.account.dto.issue.trade;

import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 担保交易响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Data
@ApiModel(value = "担保交易响应DTO")
public class GuaranteeReceiptIssueRespDto {

    /**
     * 请求记账订单号
     */
    @ApiModelProperty(value = "请求记账订单号（调用方生成）")
    private String reqAcctId;

    /**
     * 平台记账订单号
     */
    @ApiModelProperty(value = "记账订单号（账户服务生成）")
    private String acctId;

    /**
     * 记账总金额
     */
    @ApiModelProperty(value = "记账总金额")
    private BigDecimal totalAmount;

    /**
     * 平台交易流水号（主单支付流水号）
     */
    @ApiModelProperty(value = "请求订单号（主单）")
    private String srcTransId;

    /**
     * 平台交易日期
     */
    @ApiModelProperty(value = "交易日期")
    private String srcTransDate;

    /**
     * 支付通道订单号
     */
    @ApiModelProperty(value = "支付渠道订单号")
    private String backSeqId;

    /**
     * 支付通道支付成功时间
     */
    @ApiModelProperty(value = "支付渠道支付时间")
    private String backSeqTime;

    /**
     * 记账状态
     */
    @ApiModelProperty(value = "记账状态")
    private String status;

    /**
     * 担保交易详情
     */
    @ApiModelProperty(value = "担保交易明细数据")
    private List<GuaranteePaymentParam> guaranteeDepositDataList;
}
