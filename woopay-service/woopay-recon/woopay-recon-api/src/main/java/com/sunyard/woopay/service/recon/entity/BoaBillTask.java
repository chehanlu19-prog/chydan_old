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
 * 对账任务控制表
 *
 * @author daoq.c
 * @date 2021-05-13 15:05:49
 */
@Data
@TableName("boa_bill_task")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账任务控制表")
public class BoaBillTask extends Model<BoaBillTask> {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 事件ID
     */
    @ApiModelProperty(value="事件ID")
    private String eventId;
	/**
	 * 业务系统ID
	 */
	@ApiModelProperty(value="业务系统ID")
	private String bizSysId;
    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String boaDate;
    /**
     * 详情
     */
    @ApiModelProperty(value="详情")
    private String param;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态：0-任务提交 1-账单下载 2-账单解析 3-账单比对 4-结果生成 9-任务完成")
    private String state;
    /**
     * 用户名
     */
    @ApiModelProperty(value="用户名")
    private String userName;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updateTime;
}
