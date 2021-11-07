package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Created by Administrator on 2021/7/1 0001.
 */
@Data
@ApiModel(value = "用户电子账簿")
public class UserBalance {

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
     * 账户系统 id
     */
    @ApiModelProperty(value="账户系统 id")
    private String accountSysId;

    /**
     * 外部账户系统名称
     */
    @ApiModelProperty(value="账户系统名称")
    private String accountSysName;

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
