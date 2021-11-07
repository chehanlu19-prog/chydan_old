/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.service.account.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-04-09 16:08:24
 */
@Data
@ApiModel(value = "电子账簿DTO")
public class VBalanceAcctInfoDto {

    private static final long serialVersionUID = 1L;

    /**
     * 电子账簿 id
     */
    @ApiModelProperty(value="电子账簿 id")
    private String subBalanceAcctId;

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
