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
 * 对账事件账单下载通道配置
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
@TableName("boa_event_param_channel")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账事件账单下载通道配置")
public class BoaEventParamChannel extends Model<BoaEventParamChannel> {
private static final long serialVersionUID = 1L;

    /**
     * 通道编号
     */
    @TableId
    @ApiModelProperty(value="通道编号")
    private String channelParamId;
    /**
     * 通道名称
     */
    @ApiModelProperty(value="通道名称")
    private String channelName;
    /**
     * 通道描述
     */
    @ApiModelProperty(value="通道描述")
    private String channelDescription;
    /**
     * 解析报文类型：01-变长报文 02-定长报文 03-xml
     */
    @ApiModelProperty(value="解析报文类型：01-变长报文 02-定长报文 03-xml")
    private String billFormat;
    /**
     * 请求方式：http、https
     */
    @ApiModelProperty(value="请求方式：http、https")
    private String protocol;
	/**
	 * 报文字节编码：GBK、UTF-8
	 */
	@ApiModelProperty(value="报文字节编码：GBK、UTF-8")
	private String byteCode;

	/**
	 * 开始标记
	 */
	@ApiModelProperty(value="开始标记")
	private int startTag;

	/**
	 * 结束标记
	 */
	@ApiModelProperty(value="结束标记")
	private String endTag;

    /**
     * 请求地址
     */
    @ApiModelProperty(value="请求地址")
    private String requestUrl;
    /**
     * 请求参数（JSON）
     */
    @ApiModelProperty(value="请求参数（JSON）")
    private Object requestParam;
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
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;
    }
