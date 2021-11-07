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
 * @date 2021-07-05 11:08:19
 */
@Data
@TableName("desk_state")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "")
public class DeskState extends Model<DeskState> {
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
     * 路径
     */
    @ApiModelProperty(value="路径")
    private String fileStstem;
    /**
     * 总空间
     */
    @ApiModelProperty(value="总空间")
    private String size;
    /**
     * 已用空间
     */
    @ApiModelProperty(value="已用空间")
    private String used;
    /**
     * 可用空间
     */
    @ApiModelProperty(value="可用空间")
    private String avail;
    /**
     * 已用占比
     */
    @ApiModelProperty(value="已用占比")
    private String usePer;
    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String dateStr;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createTime;
    }
