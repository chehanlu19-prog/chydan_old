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
 * 上传文件信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:35
 */
@Data
@TableName("biz_upload_file_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "上传文件信息表")
public class BizUploadFileInfo extends Model<BizUploadFileInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 文件唯一标识号
     */
    @TableId
    @ApiModelProperty(value="文件唯一标识号")
    private String id;
    /**
     * 文件名称
     */
    @ApiModelProperty(value="文件名称")
    private String fileName;
    /**
     * 文件类型：01-身份证国徽面 02-身份证人像面 03-营业执照
     */
    @ApiModelProperty(value="文件类型：01-身份证国徽面 02-身份证人像面 03-营业执照")
    private String fileType;
    /**
     * 文件存储路径
     */
    @ApiModelProperty(value="文件存储路径")
    private String filePath;
    /**
     * 文件大小
     */
    @ApiModelProperty(value="文件大小")
    private String fileSize;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private String attach;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime crtTime;
    }
