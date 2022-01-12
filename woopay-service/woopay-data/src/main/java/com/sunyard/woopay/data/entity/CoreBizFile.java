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
 * 业务文件表
 *
 * @author pigx code generator
 * @date 2022-01-12 12:14:23
 */
@Data
@TableName("core_biz_file")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务文件表")
public class CoreBizFile extends Model<CoreBizFile> {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String id;

    /**
     * 机构编号
     */
    @ApiModelProperty(value="机构编号")
    private String organtId;

    /**
     * 业务日期：yyyyMMdd
     */
    @ApiModelProperty(value="业务日期：yyyyMMdd")
    private String bizDate;

    /**
     * 业务类型：01-门店导入
     */
    @ApiModelProperty(value="业务类型：01-门店导入")
    private String bizType;

    /**
     * 桶名称
     */
    @ApiModelProperty(value="桶名称")
    private String bucketName;

    /**
     * 业务文件
     */
    @ApiModelProperty(value="业务文件")
    private String bizFile;

    /**
     * 结果文件
     */
    @ApiModelProperty(value="结果文件")
    private String resultFile;

    /**
     * 总笔数
     */
    @ApiModelProperty(value="总笔数")
    private String totalCnt;

    /**
     * 已处理笔数
     */
    @ApiModelProperty(value="已处理笔数")
    private String handleCnt;

    /**
     * 状态：0-受理 1-成功 2-失败
     */
    @ApiModelProperty(value="状态：0-受理 1-成功 2-失败")
    private String status;

    /**
     * 删除标记：0-正常 1-删除
     */
    @ApiModelProperty(value="删除标记：0-正常 1-删除")
    private String deletedFlag;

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
