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

package com.sunyard.woopay.data.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Data
@TableName("acct_info_main")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "账户信息表")
public class AcctInfoMain extends Model<AcctInfoMain> {
private static final long serialVersionUID = 1L;

    /**
     * 账户号
     */
    @TableId
    @ApiModelProperty(value="账户号")
    private String acctNo;
    /**
     * 账户名称
     */
    @ApiModelProperty(value="账户名称")
    private String acctName;
    /**
     * 账户类型
     */
    @ApiModelProperty(value="账户类型")
    private String acctType;
    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String galleryId;
    /**
     * 所属源类型
     */
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;
    /**
     * 所属源编号
     */
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;
    /**
     * 外部通道用户号
     */
    @ApiModelProperty(value="外部通道用户号")
    private String outUserId;
    /**
     * 外部通道电子账户号
     */
    @ApiModelProperty(value="外部通道电子账户号")
    private String outAcctNo;
    /**
     * 账户金额
     */
    @ApiModelProperty(value="账户金额")
    private BigDecimal totalAmt;
    /**
     * 账户冻结余额
     */
    @ApiModelProperty(value="账户冻结余额")
    private BigDecimal freezeAmt;
    /**
     * 账户可用余额
     */
    @ApiModelProperty(value="账户可用余额")
    private BigDecimal usableAmt;
    /**
     * 账户在途余额
     */
    @ApiModelProperty(value="账户在途余额")
    private BigDecimal pendAmt;
    /**
     * 币种
     */
    @ApiModelProperty(value="币种")
    private String currency;
    /**
     * 账户生效时间
     */
    @ApiModelProperty(value="账户生效时间")
    private LocalDateTime effectTime;
    /**
     * 账户失效时间
     */
    @ApiModelProperty(value="账户失效时间")
    private LocalDateTime invalidTime;
    /**
     * 账户状态
     */
    @ApiModelProperty(value="账户状态")
    private String status;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
    private String deletedFlag;
    /**
     * 更新标识
     */
    @ApiModelProperty(value="更新标识")
    private String updatedFlag;
    /**
     * 可透支余额
     */
    @ApiModelProperty(value="可透支余额")
    private BigDecimal overQuota;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updatedTime;

    @ApiModelProperty(value="不可提现余额")
    private BigDecimal nonWithdrawAmt;

	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty(value="用户权限开通明细")
	private Object authTypeItem;
    }
