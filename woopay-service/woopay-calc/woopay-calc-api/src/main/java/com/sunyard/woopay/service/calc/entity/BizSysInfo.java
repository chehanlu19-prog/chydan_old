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

package com.sunyard.woopay.service.calc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 业务系统信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@Data
@TableName("biz_sys_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统信息表")
public class BizSysInfo extends Model<BizSysInfo> {
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @TableId(type = IdType.ASSIGN_UUID)
    @ApiModelProperty(value = "")
    private String id;
    /**
     * 业务系统ID
     */
    @ApiModelProperty(value = "业务系统ID")
    private String bizSysId;
    /**
     * 业务系统名称
     */
    @ApiModelProperty(value = "业务系统名称")
    private String name;
    /**
     * 业务系统类型：A-电商平台 B-供应链平台
     */
    @ApiModelProperty(value = "业务系统类型：A-电商平台 B-供应链平台")
    private String type;
    /**
     * 排序
     */
    @ApiModelProperty(value = "排序")
    private Integer sort;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime crtTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value = "修改时间")
    private LocalDateTime updTime;
    /**
     * 状态：N-正常 C-关闭
     */
    @ApiModelProperty(value = "状态：N-正常 C-关闭")
    private String status;
    /**
     * 父节点ID
     */
    @ApiModelProperty(value = "父节点ID")
    private String parentId;
    /**
     *
     */
    @ApiModelProperty(value = "", hidden = true)
    private String tenantId;
}
