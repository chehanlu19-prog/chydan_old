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

package com.sunyard.woopay.service.recon.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 对账业务数据临时表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
@TableName("boa_temp_business")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账业务数据临时表")
public class BoaTempBusiness extends Model<BoaTempBusiness> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 事件编号
     */
    @ApiModelProperty(value="事件编号")
    private String eventId;
    /**
     * 流程编号
     */
    @ApiModelProperty(value="流程编号")
    private String processId;
    /**
     * 业务数据行标
     */
    @ApiModelProperty(value="业务数据行标")
    private String rowIndex;
    /**
     * 业务数据行数据
     */
    @ApiModelProperty(value="业务数据行数据")
    private String rowData;
    /**
     * 自定义参数（JSON）
     */
    @ApiModelProperty(value="自定义参数（JSON）")
    private Object metadata;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    }
