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
 * 用户进件申请表
 *
 * @author pigx code generator
 * @date 2021-03-18 20:21:53
 */
@Data
@TableName("v_user_application")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "用户进件申请表")
public class VUserApplication extends Model<VUserApplication> {
private static final long serialVersionUID = 1L;

    /**
     * 申请id
     */
    @TableId
    @ApiModelProperty(value="申请id")
    private String applyId;

	@ApiModelProperty(value="用户请求id")
	private String reqApplyId;

	@ApiModelProperty(value="账务返回id")
	private String resApplyId;
    /**
     * 用户类型
     */
    @ApiModelProperty(value="用户类型")
    private String userType;

    /**
     * 业务系统编号
     */
    @ApiModelProperty(value="业务系统编号")
    private String bizSysId;
    /**
     * 业务用户号
     */
    @ApiModelProperty(value="业务用户号")
    private String bizUserId;

	/**
	 *账户验证信息
	 */
	@ApiModelProperty(value="账户验证信息")
	private Object acctValidation;

	/**
     * 申请结果
     */
    @ApiModelProperty(value="申请结果")
    private String applyResult;
    /**
     * 通知状态
	 * 0 全未通知
	 * 1 申请结果已通知
	 * 2 账户验证已通知
	 * 3 全已通知
     */
    @ApiModelProperty(value="通知状态")
    private String notifyStatus;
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
