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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 对账单文件记录表
 *
 * @author pigx code generator
 * @date 2022-03-07 18:00:34
 */
@Data
@TableName("re_bill_record_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账单文件记录表")
public class ReBillRecordLog extends Model<ReBillRecordLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 机构号
     */
    @ApiModelProperty(value="机构号")
    private String organId;

    /**
     * 对账单日期
     */
    @ApiModelProperty(value="对账单日期")
    private LocalDate billDate;

    /**
     * 记录日期
     */
    @ApiModelProperty(value="记录日期")
    private LocalDate recorddate;

    /**
     * 对账单类型：01-下载中金对账单文件  02-下载商户对账单文件  03-上传中金对账单文件
     */
    @ApiModelProperty(value="对账单类型：01-下载中金对账单文件  02-下载商户对账单文件  03-上传中金对账单文件")
    private String billType;

    /**
     * 文件类型：01-日账单  02-月账单
     */
    @ApiModelProperty(value="文件类型：01-日账单  02-月账单")
    private String fileType;

    /**
     * 文件编号
     */
    @ApiModelProperty(value="文件编号")
    private String billFileId;

    /**
     * 文件名称
     */
    @ApiModelProperty(value="文件名称")
    private String billFileName;

    /**
     * 状态 01-成功 02-失败
     */
    @ApiModelProperty(value="状态 01-成功 02-失败")
    private String status;

    /**
     * 处理码
     */
    @ApiModelProperty(value="处理码")
    private String handlerCode;

    /**
     * 处理描述
     */
    @ApiModelProperty(value="处理描述")
    private String handlerMsg;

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
