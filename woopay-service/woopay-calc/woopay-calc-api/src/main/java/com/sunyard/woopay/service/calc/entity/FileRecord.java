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

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 *  统一文件上传表
 *
 * @author pigx code generator
 * @date 2021-03-24 17:03:36
 */
@Data
@TableName("file_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = " 统一文件上传表")
public class FileRecord extends Model<FileRecord> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String fileId;
    /**
     * 文件名称
     */
    @ApiModelProperty(value="文件名称")
    private String fileName;
    /**
     * 文件来源
     */
    @ApiModelProperty(value="文件来源")
    private String fileSource;
    /**
     * 文件存储完整路径
     */
    @ApiModelProperty(value="文件存储完整路径")
    private String filePath;
    /**
     * 文件大小
     */
    @ApiModelProperty(value="文件大小")
    private String fileSize;
    /**
     * 创建用户编号
     */
    @ApiModelProperty(value="创建用户编号")
    private String createdUserId;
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
    }
