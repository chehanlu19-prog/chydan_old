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

package com.sunyard.woopay.service.payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 业务系统商户信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:35
 */
@Data
@TableName("biz_sys_mch_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统商户信息表")
public class BizSysMchInfo extends Model<BizSysMchInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 业务系统ID
     */
    @ApiModelProperty(value="业务系统ID")
    private String bizSysId;
    /**
     * 业务系统商户号
     */
    @ApiModelProperty(value="业务系统商户号")
    private String bizMchId;
    /**
     * 业务系统商户名称
     */
    @ApiModelProperty(value="业务系统商户名称")
    private String bizMchName;
    /**
     * 状态：N-正常 C-关闭
     */
    @ApiModelProperty(value="状态：N-正常 C-关闭")
    private String status;
    /**
     * 商户扩展属性
     */
    @ApiModelProperty(value="商户扩展属性")
    private String params;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private LocalDateTime crtTime;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private LocalDateTime updTime;
    }
