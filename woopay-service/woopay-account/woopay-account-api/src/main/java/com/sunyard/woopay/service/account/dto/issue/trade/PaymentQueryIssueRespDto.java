package com.sunyard.woopay.service.account.dto.issue.trade;

import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentResult;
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
public class PaymentQueryIssueRespDto {

    /**
     * 账务流水号
     */
    @ApiModelProperty(value="账务流水号")
    private String acctId;

    /**
     * 请求账务流水号
     */
    @ApiModelProperty(value="请求账务流水号")
    private String reqAcctId;

    /**
     * 业务系统编号
     */
    @ApiModelProperty(value="业务系统编号")
    private String bizSysId;
    /**
     * 用户号
     */
    @ApiModelProperty(value="用户号")
    private String bizUsrId;
    /**
     * 记账类型
     */
    @ApiModelProperty(value="记账类型")
    private String acctType;
    /**
     * 总金额
     */
    @ApiModelProperty(value="总金额")
    private BigDecimal totalAmount;
    /**
     * 平台交易流水号
     */
    @ApiModelProperty(value="平台交易流水号")
    private String srcTransId;
    /**
     * 平台交易日期
     */
    @ApiModelProperty(value="平台交易日期")
    private String srcTransDate;
    /**
     * 支付通道流水号
     */
    @ApiModelProperty(value="支付通道流水号")
    private String chnBackId;
    /**
     * 支付成功时间
     */
    @ApiModelProperty(value="支付成功时间")
    private String chnBackTime;
    /**
     * 支付类型
     */
    @ApiModelProperty(value="支付类型")
    private String gateBankId;
    /**
     * 支付通道
     */
    @ApiModelProperty(value="支付通道")
    private String gateChnId;

    /**
     * 记账状态
     */
    @ApiModelProperty(value="记账状态")
    private String status;

    /**
     * 担保交易详情
     */
    private List<GuaranteePaymentResult> guaranteeDepositDataList;
}
