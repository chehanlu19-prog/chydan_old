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
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对账单文件下载记录表
 *
 * @author wd
 * @date 2022-03-04 15:22:43
 */
@Data
@TableName("re_download_bill_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账单文件下载记录表")
public class ReDownloadBillLog extends Model<ReDownloadBillLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Integer id;

    /**
     * 机构号
     */
    @ApiModelProperty(value="机构号")
    private String organId;

    /**
     * 对账单类型
     */
    @ApiModelProperty(value="对账单类型")
    private String billType;

    /**
     * 对账单日期
     */
    @ApiModelProperty(value="对账单日期")
    private String billDate;

    /**
     * 文件类型
     */
    @ApiModelProperty(value="文件类型")
    private String fileType;

    /**
     * 下载结果
     */
    @ApiModelProperty(value="下载结果")
    private String status;

    /**
     * 错误码
     */
    @ApiModelProperty(value="错误码")
    private String errorCode;

    /**
     * 错误描述
     */
    @ApiModelProperty(value="错误描述")
    private String errorMsg;

    /**
     * 创建者
     */
    @ApiModelProperty(value="创建者")
    private String createdUser;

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
