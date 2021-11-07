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
 * 对账文件生成记录表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
@TableName("boa_file_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账文件生成记录表")
public class BoaFileRecord extends Model<BoaFileRecord> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String id;
    /**
     * 业务系统编号
     */
    @ApiModelProperty(value="业务系统编号")
    private String bizSysId;
    /**
     * 收款商户
     */
    @ApiModelProperty(value="收款商户")
    private String bizUserId;
    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String boaDate;
    /**
     * 文件名称
     */
    @ApiModelProperty(value="文件名称")
    private String fileName;
    /**
     * 桶名称
     */
    @ApiModelProperty(value="桶名称")
    private String bucketName;
    /**
     * 类型
     */
    @ApiModelProperty(value="类型")
    private String type;
    /**
     * 文件大小
     */
    @ApiModelProperty(value="文件大小")
    private Long fileSize;
    /**
     * 上传时间
     */
    @ApiModelProperty(value="上传时间")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updateTime;
    }
