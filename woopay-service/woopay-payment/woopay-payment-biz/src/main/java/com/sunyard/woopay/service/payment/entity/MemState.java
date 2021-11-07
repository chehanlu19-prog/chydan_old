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

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 
 *
 * @author pigx code generator
 * @date 2021-07-01 14:43:39
 */
@Data
@TableName("mem_state")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "")
public class MemState extends Model<MemState> {
private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId
    @ApiModelProperty(value="ID")
    private String id;
    /**
     * ip地址
     */
    @ApiModelProperty(value="ip地址")
    private String hostName;
    /**
     * 总内存
     */
    @ApiModelProperty(value="总内存")
    private String total;
    /**
     * 已用内存
     */
    @ApiModelProperty(value="已用内存")
    private String used;
    /**
     * 可用内存
     */
    @ApiModelProperty(value="可用内存")
    private String free;
    /**
     * 已用占比
     */
    @ApiModelProperty(value="已用占比")
    private Double usePer;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createTime;
    }
