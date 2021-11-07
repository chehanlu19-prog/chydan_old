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
 * 对账数据解析规则
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
@TableName("boa_rule_analysis")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账数据解析规则")
public class BoaRuleAnalysis extends Model<BoaRuleAnalysis> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 解析模板名称
     */
    @ApiModelProperty(value="解析模板名称")
    private String ruleName;
    /**
     * 解析规则
     */
    @ApiModelProperty(value="解析规则")
    private Object ruleTemplate;
    /**
     * 规则描述
     */
    @ApiModelProperty(value="规则描述")
    private String ruleDescription;
    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String channelParamId;
    /**
     * 解析报文类型：01-变长报文 02-定长报文 03-xml
     */
    @ApiModelProperty(value="解析报文类型：01-变长报文 02-定长报文 03-xml")
    private String billFormat;

	/**
	 * 报文解析编码
	 */
	@ApiModelProperty(value="报文解析编码")
	private String byteCode;
	/**
	 * 文件读取开始下标
	 */
	@ApiModelProperty(value="文件读取开始下标")
	private String startIndex;
	/**
	 * 文件读取结束标识
	 */
	@ApiModelProperty(value="文件读取结束标识")
	private String finishTag;
	/**
	 * 过滤数据
	 */
	@ApiModelProperty(value="过滤数据")
	private String filterContent;

    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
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
