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
 * 收单路由
 *
 * @author pigx code generator
 * @date 2021-11-19 16:30:57
 */
@Data
@TableName("core_acq_route")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "收单路由")
public class CoreAcqRoute extends Model<CoreAcqRoute> {
private static final long serialVersionUID = 1L;

    /**
     * 收单路由编号
     */
    @TableId
    @ApiModelProperty(value="收单路由编号")
    private String id;
    /**
     * 商户编号
     */
    @ApiModelProperty(value="商户编号")
    private String merchantId;
    /**
     * 收单通道编号
     */
    @ApiModelProperty(value="收单通道编号")
    private String galleryId;
    /**
     * 资金方编号
     */
    @ApiModelProperty(value="资金方编号")
    private String funderId;
    /**
     * 标识状态
     */
    @ApiModelProperty(value="标识状态")
    private String flagStatus;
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
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;
    }
