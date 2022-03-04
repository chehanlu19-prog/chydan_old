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
 * 对账进度表
 *
 * @author li.xiang
 * @date 2022-03-04 10:48:27
 */
@Data
@TableName("re_process_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账进度表")
public class ReProcessLog extends Model<ReProcessLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 对账进度编号
     */
    @ApiModelProperty(value="对账进度编号")
    private String processId;

    /**
     * 账单日期
     */
    @ApiModelProperty(value="账单日期")
    private LocalDateTime billDate;

    /**
     * 执行日期
     */
    @ApiModelProperty(value="执行日期")
    private LocalDateTime reconDate;

    /**
     * 执行开始时间
     */
    @ApiModelProperty(value="执行开始时间")
    private LocalDateTime startTime;

    /**
     * 执行结束时间
     */
    @ApiModelProperty(value="执行结束时间")
    private LocalDateTime endTime;

    /**
     * 节点进度：01-数据同步 02-通道对账 03-订单对账 04-账务统计 05-机构对账单生成
     */
    @ApiModelProperty(value="节点进度：01-数据同步 02-通道对账 03-订单对账 04-账务统计 05-机构对账单生成")
    private String processNode;

    /**
     * 任务结果：01-执行中02-执行成功03-执行失败04-存在异常
     */
    @ApiModelProperty(value="任务结果：01-执行中02-执行成功03-执行失败04-存在异常")
    private String processResult;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updatedTime;

}
