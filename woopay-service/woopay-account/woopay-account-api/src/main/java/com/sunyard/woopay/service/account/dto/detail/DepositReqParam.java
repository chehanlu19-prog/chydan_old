package com.sunyard.woopay.service.account.dto.detail;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/25 0025 14:56
 * @Description: 充值参数
 */
@Getter
@Setter
@ApiModel(value = "即时到账请求明细数据")
public class DepositReqParam {

    /**
     * 商户订单号
     */
    @ApiModelProperty(value = "商户请求订单号")
    private String srcMchTransId;

    /**
     * 记账的电子账簿 ID
     */
    @ApiModelProperty(value = "商户请求订单号")
    private String balanceAcctId;

    /**
     * 交易金额
     */
    @ApiModelProperty(value = "商户子单交易金额")
    private BigDecimal amount;

    /**
     * 手续费
     */
    @ApiModelProperty(value = "商户子单手续费")
    private BigDecimal feeAmount;

    /**
     * 实收金额
     */
    @ApiModelProperty(value = "商户子单实收金额")
    private BigDecimal actualAmount;

    /**
     * 充值类型
     */
    @ApiModelProperty(value = "充值类型")
    private String depositType;

    /**
     * 网关银行
     */
    @ApiModelProperty(value = "网关银行")
    private String gateBankId;

    /**
     * 支付通道订单号
     */
    @ApiModelProperty(value = "支付通道订单号")
    private String backSeqId;

    /**
     * 支付通道支付成功时间
     */
    @ApiModelProperty(value = "支付通道支付成功时间")
    private String backSeqTime;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 自定义数据
     */
    @ApiModelProperty(value = "自定义数据")
    private String metadata;

    /**
     * 扩展参数
     */
    @ApiModelProperty(value = "扩展参数")
    private Extra extra;
}
