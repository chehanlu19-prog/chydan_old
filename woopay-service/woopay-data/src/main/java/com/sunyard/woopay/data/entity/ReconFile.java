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
 * 对账文件表
 *
 * @author daoq.c
 * @date 2021-12-18 11:54:19
 */
@Data
@TableName("recon_file")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账文件表")
public class ReconFile extends Model<ReconFile> {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String id;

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
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String reconDate;

    /**
     * 交易场景
     */
    @ApiModelProperty(value="交易场景")
    private String trxScences;

    /**
     * 申请类型
     */
    @ApiModelProperty(value="申请类型")
    private String fileName;

    /**
     * 申请数据
     */
    @ApiModelProperty(value="申请数据")
    private String bucketName;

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
     * 删除标识
     */
    @ApiModelProperty(value="删除标识")
    private String deletedFlag;

    /**
     * 更新标识
     */
    @ApiModelProperty(value="更新标识")
    private String updatedFlag;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

    /**
     * 备用1
     */
    @ApiModelProperty(value="备用1")
    private Object reserve1;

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
