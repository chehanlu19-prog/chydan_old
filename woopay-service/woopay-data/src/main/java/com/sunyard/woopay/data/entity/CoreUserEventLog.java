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
 * 用户事件表
 *
 * @author pigx code generator
 * @date 2023-03-29 16:33:07
 */
@Data
@TableName("core_user_event_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "用户事件表")
public class CoreUserEventLog extends Model<CoreUserEventLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId
    @ApiModelProperty(value="自增主键")
    private Long id;

    /**
     * 客户编号
     */
    @ApiModelProperty(value="客户编号")
    private String customerId;

    /**
     * 微信openId
     */
    @ApiModelProperty(value="微信openId")
    private String openId;

    /**
     * 事件类型
     */
    @ApiModelProperty(value="事件类型")
    private String eventType;

    /**
     * 用户行为
     */
    @ApiModelProperty(value="用户行为")
    private String userBehavior;

    /**
     * 触发事件
     */
    @ApiModelProperty(value="触发事件")
    private LocalDateTime tiggerTime;

    /**
     * ip地址
     */
    @ApiModelProperty(value="ip地址")
    private String ipAddress;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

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
