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

package com.sunyard.woopay.credit.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 业务用户信息表
 *
 * @author pigx code generator
 * @date 2021-03-18 14:24:12
 */
@Data
@TableName("v_usr_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务用户信息表")
public class VUsrInfo extends Model<VUsrInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String userId;
    /**
     * 业务用户号
     */
    @ApiModelProperty(value="业务用户号")
    private String bizUsrId;
    /**
     * 业务用户名称
     */
    @ApiModelProperty(value="业务用户名称")
    private String refUsrName;
    /**
     * 用户类型
     */
    @ApiModelProperty(value="用户类型")
    private String usrType;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;
    /**
     * 进件标识
     */
    @ApiModelProperty(value="进件标识")
    private String applyFlag;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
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
