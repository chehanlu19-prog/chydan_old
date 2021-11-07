package com.sunyard.woopay.service.account.dto.detail;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
@ApiModel(value = "担保交易支付详情")
public class GuaranteePaymentParam {

    /**
     * 业务系统用户（收款）
     */
    @ApiModelProperty(value = "业务系统用户（收款人，即商户）")
    private String bizUsrId;

    /**
     * 商户订单号
     */
    @ApiModelProperty(value = "商户请求订单号")
    private String srcMchTransId;

    /**
     * 交易金额
     */
    @ApiModelProperty(value = "商户订单金额")
    private BigDecimal amount;

    /**
     * 手续费
     */
    @ApiModelProperty(value = "商户订单手续费")
    private BigDecimal feeAmount;

    /**
     * 实收金额
     */
    @ApiModelProperty(value = "商户订单实收金额")
    private BigDecimal actualAmount;

    /**
     * 支付类型
     */
    @ApiModelProperty(value = "网关银行")
    private String gateBankId;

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

    /**
     * 电子账簿号
     */
    @ApiModelProperty(value = "电子账簿号")
    private String balanceAcctId;
}
