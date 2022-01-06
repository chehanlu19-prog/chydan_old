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
 * 机构业务配置
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:46
 */
@Data
@TableName("core_organ_biz_conf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "机构业务配置")
public class CoreOrganBizConf extends Model<CoreOrganBizConf> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String id;
    /**
     * 机构编号
     */
    @ApiModelProperty(value="机构编号")
    private String organId;

	/**
	 * 机构类型
	 */
	@ApiModelProperty(value = "机构类型")
	private String organType;
    /**
     * 收单通道编号
     */
    @ApiModelProperty(value="收单通道编号")
    private String galleryId;
    /**
     * 支付渠道
     */
    @ApiModelProperty(value="支付渠道")
    private String payChannel;
    /**
     * 支付方式编号
     */
    @ApiModelProperty(value="支付方式编号")
    private String payMethId;
    /**
     * 优先顺序
     */
    @ApiModelProperty(value="优先顺序")
    private String sort;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;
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
    private LocalDateTime uodatedTime;
    }
