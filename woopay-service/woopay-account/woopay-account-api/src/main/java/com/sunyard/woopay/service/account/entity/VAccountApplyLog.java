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
 * 账户进件申请流水表
 *
 * @author daoq.c
 * @date 2021-03-21 11:10:55
 */
@Data
@TableName("v_account_apply_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "账户进件申请流水表")
public class VAccountApplyLog extends Model<VAccountApplyLog> {
private static final long serialVersionUID = 1L;

    /**
     * 平台唯一主键
     */
    @TableId
    @ApiModelProperty(value="唯一主键")
    private String applyId;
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
     * 用户类型：企业用户-E ，个人用户-P
     */
    @ApiModelProperty(value="用户类型：企业用户-E ，个人用户-P")
    private String userType;
    /**
     * 进件类型：新开户-1 ，增加第三方账户开户-2
     */
    @ApiModelProperty(value="进件类型：新开户-1 ，增加第三方账户开户-2")
    private String applyType;
    /**
     * 账户路由编号
     */
    @ApiModelProperty(value="账户路由编号")
    private String accountRouteId;
    /**
     * 进件流水号(业务系统提供)
     */
    @ApiModelProperty(value="进件流水号(业务系统提供)")
    private String reqApplyId;
    /**
     * 进件数据
     */
    @ApiModelProperty(value="进件数据")
    private String reqApplyData;
    /**
     * 进件状态
     */
    @ApiModelProperty(value="进件状态")
    private String status;
    /**
     * 触发轮询：0-否 1-是
     */
    @ApiModelProperty(value="触发轮询：0-否 1-是")
    private String isQuery;
    /**
     * 外部账户系统返回订单号
     */
    @ApiModelProperty(value="外部账户系统返回订单号")
    private String backApplyId;
    /**
     * 外部账户系统返回数据
     */
    @ApiModelProperty(value="外部账户系统返回数据")
    private Object backData;
    /**
     * 账户验证信息
     */
    @ApiModelProperty(value="账户验证信息")
    private Object acctValidation;
    /**
     * 错误码
     */
    @ApiModelProperty(value="错误码")
    private String errCode;
    /**
     * 错误信息
     */
    @ApiModelProperty(value="错误信息")
    private String errMessage;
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
