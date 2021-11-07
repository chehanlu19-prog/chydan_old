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

package com.sunyard.woopay.service.payment.account.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 外部账户系统表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:22
 */
@Data
@TableName("v_account_system_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "外部账户系统表")
public class VAccountSystemInfo extends Model<VAccountSystemInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 账户系统编号
     */
    @TableId
    @ApiModelProperty(value="账户系统编号")
    private String accountSysId;
    /**
     * 账户系统名称
     */
    @ApiModelProperty(value="账户系统名称")
    private String accountSysName;
    /**
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private String mchId;
    /**
     * 参数域
     */
    @ApiModelProperty(value="参数域")
    private Object params;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime crtTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updTime;
    }
