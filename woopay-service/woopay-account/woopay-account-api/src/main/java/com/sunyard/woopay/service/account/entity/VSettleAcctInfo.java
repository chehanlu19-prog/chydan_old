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

package com.sunyard.woopay.service.account.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 绑定账户信息表
 *
 * @author hwx
 * @date 2021-03-18 10:50:13
 */
@Data
@TableName("v_settle_acct_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "绑定账户信息表")
public class VSettleAcctInfo extends Model<VSettleAcctInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 绑定账户ID
     */
    @TableId
    @ApiModelProperty(value="绑定账户ID")
    private String settleAcctId;
    /**
     * 业务用户号
     */
    @ApiModelProperty(value="业务用户号")
    private String bizUsrId;
    /**
     * 账户类型
     */
    @ApiModelProperty(value="账户类型")
    private String acctType;
    /**
     * 外部账户系统
     */
    @ApiModelProperty(value="外部账户系统")
    private String refSysId;
    /**
     * 外部账户系统用户号
     */
    @ApiModelProperty(value="外部账户系统用户号")
    private String refSysUserId;
    /**
     * 外部账户系统绑定账户ID
     */
    @ApiModelProperty(value="外部账户系统绑定账户ID")
    private String refSettleAcctId;
    /**
     * 银行账户类型
     */
    @ApiModelProperty(value="银行账户类型")
    private String bankAcctType;
    /**
     * 开户银行编码
     */
    @ApiModelProperty(value="开户银行编码")
    private String bankCode;
    /**
     * 开户银行省市编码
     */
    @ApiModelProperty(value="开户银行省市编码")
    private String bankAddressCode;
    /**
     * 开户银行联行号
     */
    @ApiModelProperty(value="开户银行联行号")
    private String bankBranchCode;
    /**
     * 银行账号
     */
    @ApiModelProperty(value="银行账号")
    private String bankAcctNo;
    /**
     * 户名
     */
    @ApiModelProperty(value="户名")
    private String bankAcctName;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;
    }
