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
@Setter
@Getter
@ApiModel(value = "即时到账响应明细数据")
public class DepositRespParam {

    /**
     * 商户订单号
     */
    @ApiModelProperty(value = "商户请求订单号")
    private String srcMchTransId;

    /**
     * 交易金额
     */
    @ApiModelProperty(value = "商户子单交易金额")
    private BigDecimal amount;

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
     * 记账状态
     */
    @ApiModelProperty(value = "记账状态")
    private String status;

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



/*========================================账户服务内部使用==============================================*/
    /**
     * 云直通返回，失败原因
     */
    @ApiModelProperty(value = "备注")
    private String reason;

    /**
     * 合并支付子订单系统订单号
     */
    @ApiModelProperty(value = "备注")
    private String depositId;

    /**
     * 记账的电子账簿 ID
     */
    @ApiModelProperty(value = "备注")
    private String balanceAcctId;

    /**
     * 已退款金额
     */
    @ApiModelProperty(value = "备注")
    private BigDecimal refundAmount;
}
