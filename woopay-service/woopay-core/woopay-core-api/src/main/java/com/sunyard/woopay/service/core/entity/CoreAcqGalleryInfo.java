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

package com.sunyard.woopay.service.core.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 收单通道信息
 *
 * @author pigx code generator
 * @date 2021-11-19 16:29:27
 */
@Data
@TableName("core_acq_gallery_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "收单通道信息")
public class CoreAcqGalleryInfo extends Model<CoreAcqGalleryInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 通道编号
     */
    @TableId
    @ApiModelProperty(value="通道编号")
    private String galleryId;
    /**
     * 通道名称
     */
    @ApiModelProperty(value="通道名称")
    private String galleryName;
    /**
     * 通道序号
     */
    @ApiModelProperty(value="通道序号")
    private String gallerySeqNo;
    /**
     * 通道状态
     */
    @ApiModelProperty(value="通道状态")
    private String status;
    /**
     * 通道参数
     */
    @ApiModelProperty(value="通道参数")
    private Object galleryParam;
    /**
     * 通道生效时间
     */
    @ApiModelProperty(value="通道生效时间")
    private LocalDateTime galleryEffectTime;
    /**
     * 通道失效时间
     */
    @ApiModelProperty(value="通道失效时间")
    private LocalDateTime galleryInvalidTime;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
    private String deletedFlag;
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
    }
