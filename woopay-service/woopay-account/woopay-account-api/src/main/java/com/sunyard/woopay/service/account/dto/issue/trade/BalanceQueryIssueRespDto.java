package com.sunyard.woopay.service.account.dto.issue.trade;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 电子账簿查询响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Data
public class BalanceQueryIssueRespDto {

    /**
     * 电子账簿 id
     */
    @ApiModelProperty(value="电子账簿 id")
    private String balanceAcctId;

    /**
     * 业务用户号
     */
    @ApiModelProperty(value="业务用户号")
    private String bizUserId;
    /**
     * 外部账户系统
     */
    @ApiModelProperty(value="外部账户系统")
    private String refSysId;

    /**
     * 外部账户系统名称
     */
    @ApiModelProperty(value="外部账户系统名称")
    private String refSysName;

    /**
     * 可用余额
     */
    @ApiModelProperty(value="可用余额")
    private BigDecimal settledAmount;

    /**
     * 不可用余额
     */
    @ApiModelProperty(value="不可用余额")
    private BigDecimal expensingAmount;
}
