package com.sunyard.woopay.service.account.dto.detail;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
@ApiModel(value = "担保交易支付详情")
public class GuaranteePaymentResult {

    /**
     * 业务系统用户（收款）
     */
    private String bizUsrId;

    /**
     * 商户订单号
     */
    private String srcMchTransId;

    /**
     * 交易金额
     */
    private BigDecimal amount;

    /**
     * 手续费
     */
    private BigDecimal feeAmount;

    /**
     * 实收金额
     */
    private BigDecimal actualAmount;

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
     * 备注
     */
    private String remark;

    /**
     * 自定义数据
     */
    private String metadata;

    /**
     * 扩展参数
     */
    private Extra extra;

    /**
     * 电子账簿号
     */
    private String balanceAcctId;

    /**
     * 子单交易状态
     */
    private String status;

    /**
     * 云直通返回，合并支付担保下单子订单系统订单号
     */
    private String guaranteeDepositId;

    /**
     * 云直通返回，失败原因
     */
    private String reason;
}
