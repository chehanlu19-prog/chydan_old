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
import java.math.BigDecimal;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 
 *
 * @author li.xiang
 * @date 2022-02-22 15:20:40
 */
@Data
@TableName("cr_user_quota_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "")
public class CrUserQuotaLog extends Model<CrUserQuotaLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private Long id;

    /**
     * 用户类型
     */
    @ApiModelProperty(value="用户类型")
    private String userType;

    /**
     * 用户号
     */
    @ApiModelProperty(value="用户号")
    private String userId;

    /**
     * 用户名称
     */
    @ApiModelProperty(value="用户名称")
    private String userName;

    /**
     * 支付场景
     */
    @ApiModelProperty(value="支付场景")
    private String payScenes;

    /**
     * 订单编号
     */
    @ApiModelProperty(value="订单编号")
    private String orderId;

    /**
     * 变更方向
     */
    @ApiModelProperty(value="变更方向")
    private String changeDrctn;

    /**
     * 变更金额
     */
    @ApiModelProperty(value="变更金额")
    private BigDecimal changeAmt;

    /**
     * 变更日期
     */
    @ApiModelProperty(value="变更日期")
    private LocalDateTime changeDate;

    /**
     * 币种
     */
    @ApiModelProperty(value="币种")
    private String currency;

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

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

}
