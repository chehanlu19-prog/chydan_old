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
import java.util.Date;

/**
 *
 *
 * @author pigx code generator
 * @date 2021-11-25 14:34:49
 */
@Data
@TableName("core_invoke_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "")
public class CoreInvokeLog extends Model<CoreInvokeLog> {
    private static final long serialVersionUID = 1L;

    /**
     * 调用编号
     */
    @TableId
    @ApiModelProperty(value="调用编号")
    private String invokeId;
    /**
     * 用户号
     */
    @ApiModelProperty(value = "用户编号")
    private String customerId;
    /**
     * 实名认证-01 人脸识别-02
     */
    @ApiModelProperty(value="实名认证-01 人脸识别-02")
    private String invokeType;
    /**
     * 请求信息
     */
    @ApiModelProperty(value="请求信息")
    private String reqInfo;
    /**
     * 响应信息
     */
    @ApiModelProperty(value="响应信息")
    private String respInfo;
    /**
     * 调用状态 00-失败 01-成功
     */
    @ApiModelProperty(value="调用状态 00-失败 01-成功")
    private String invokeStatus;
    /**
     * 成功-01 失败-00
     */
    @ApiModelProperty(value="成功-01 失败-00")
    private String bizStatus;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private String  createdTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private String updatedTime;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
    private String deletedFlag;
    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;
    /**
     * 备用1
     */
    @ApiModelProperty(value="备用1")
    private String reserve1;
    /**
     * 备用2
     */
    @ApiModelProperty(value="备用2")
    private String reserve2;
    /**
     * 备用3
     */
    @ApiModelProperty(value="备用3")
    private String reserve3;
    /**
     * 备用4
     */
    @ApiModelProperty(value="备用4")
    private String reserve4;
}
