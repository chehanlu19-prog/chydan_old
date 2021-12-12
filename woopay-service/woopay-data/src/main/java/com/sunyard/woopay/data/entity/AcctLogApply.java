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

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 开户申请表
 *
 * @author daoq.c
 * @date 2021-11-23 21:23:16
 */
@Data
@TableName("acct_log_apply")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "开户申请表")
public class AcctLogApply extends Model<AcctLogApply> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String applyId;

    /**
     * 所属源编号
     */
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    /**
     * 所属源名称
     */
    @ApiModelProperty(value="所属源名称")
    private String blngSrcName;

    /**
     * 所属源类型
     */
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String galleryId;

    /**
     * 账户类型（00-企业，01-个体）
     */
    @ApiModelProperty(value="账户类型（00-企业，01-个体）")
    private String acctType;

    /**
     * 申请类型
     */
    @ApiModelProperty(value="申请类型")
    private String applyType;

    /**
     * 申请数据
     */
    @ApiModelProperty(value="申请数据")
    private Object applyData;

    /**
     * 通道请求流水号
     */
    @ApiModelProperty(value="通道请求流水号")
    private String galleryReqId;

    /**
     * 通道返回流水号
     */
    @ApiModelProperty(value="通道返回流水号")
    private String galleryBackId;

    /**
     * 通道返回数据
     */
    @ApiModelProperty(value="通道返回数据")
    private Object galleryBackData;

    /**
     * 通道返回其他数据，存放绑卡确认结果
     */
    @ApiModelProperty(value="通道返回其他数据")
    private Object galleryBackOtherData;

    /**
     * 申请状态
     */
    @ApiModelProperty(value="申请状态")
    private String applyStatus;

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
     * 删除标记
     */
    @ApiModelProperty(value="删除标记：0-未删除 1-已删除")
    private String deletedFlag;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

    /**
     * 备用1
     */
    @ApiModelProperty(value="备用1")
    private String reserve1;

    /**
     * 备用2
     */
    @ApiModelProperty(value="备用2")
    private String reserve2;

    /**
     * 备用3
     */
    @ApiModelProperty(value="备用3")
    private String reserve3;

    /**
     * 备用4
     */
    @ApiModelProperty(value="备用4")
    private String reserve4;
    }
