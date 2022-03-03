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
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通道对账任务表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Data
@TableName("re_gallery_task")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "通道对账任务表")
public class ReGalleryTask extends Model<ReGalleryTask> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 任务编号
     */
    @ApiModelProperty(value="任务编号")
    private String taskId;

    /**
     * 外键 对账总控流程表主键
     */
    @ApiModelProperty(value="外键 对账总控流程表主键")
    private String processId;

    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String galleryId;

    /**
     * 账单日期
     */
    @ApiModelProperty(value="账单日期")
    private String billDate;

    /**
     * 对账执行日期
     */
    @ApiModelProperty(value="对账执行日期")
    private String reconDate;

    /**
     * 对账开始时间
     */
    @ApiModelProperty(value="对账开始时间")
    private String reconStartTime;

    /**
     * 对账结束时间
     */
    @ApiModelProperty(value="对账结束时间")
    private String reconEndTime;

    /**
     * 对账进度：01-通道对账单下载 02-通道对账单解析入库 03-数据比对
     */
    @ApiModelProperty(value="对账进度：01-通道对账单下载 02-通道对账单解析入库 03-数据比对")
    private String progress;

    /**
     * 任务状态：01-执行中 02-执行成功 03-执行失败
     */
    @ApiModelProperty(value="任务状态：01-执行中 02-执行成功 03-执行失败")
    private String status;

    /**
     * 差错处理状态：00 无差错 01 待处理  02 处理中  03 处理成功 04 处理失败
     */
    @ApiModelProperty(value="差错处理状态：00 无差错 01 待处理  02 处理中  03 处理成功 04 处理失败")
    private String missHandlerStatus;

    /**
     * 重试次数
     */
    @ApiModelProperty(value="重试次数")
    private String retryNum;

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
