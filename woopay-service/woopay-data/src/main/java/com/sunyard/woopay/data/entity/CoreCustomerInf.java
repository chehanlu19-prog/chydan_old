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

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客户基本信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:31:00
 */
@Data
@TableName("core_customer_inf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "客户基本信息表")
public class CoreCustomerInf extends Model<CoreCustomerInf> {
private static final long serialVersionUID = 1L;
    /**
     * 客户编号
     */
    @TableId
    @ApiModelProperty(value="客户编号")
    private String customerId;
    /**
     * 客户名称
     */
    @ApiModelProperty(value="客户名称")
    private String customerName;
    /**
     * 客户在woopay小程序的唯一识别号
     */
    @ApiModelProperty(value="客户在woopay小程序的唯一识别号")
    private String unionId;
    /**
     * 手机号码
     */
    @ApiModelProperty(value="手机号码")
    private String phoneNumber;
    /**
     * 邮箱
     */
    @ApiModelProperty(value="邮箱")
    private String email;
    /**
     * 交易授权码
     */
    @ApiModelProperty(value="交易授权码")
    private String password;
    /**
     * 证件信息
     */
    @ApiModelProperty(value="证件信息")
    private String idCardInfo;
    /**
     * 人脸识别结果
     */
    @ApiModelProperty(value="人脸识别结果")
    private String faceRecognition;
    /**
     * 客户状态
     */
    @ApiModelProperty(value="客户状态")
    private String customerStatus;
    /**
     * 实名状态
     */
    @ApiModelProperty(value="实名状态")
    private String realNameStatus;
    /**
     * 扩展字段
     */
//	@TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value="扩展字段")
    private String ext;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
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

    @ApiModelProperty(value="授信状态")
    private String  creditStatus;

    @ApiModelProperty(value="实名失败次数")
    private String  errAuthNum;

    @ApiModelProperty(value="人脸失败次数")
    private String  errFaceNum;

    @ApiModelProperty(value="失败原因")
    private String  errCode;

    @ApiModelProperty(value="姓名")
    private String  idName;

    @ApiModelProperty(value="身份证号")
    private String  idNo;

    @ApiModelProperty(value="人脸图片(oss地址)")
    private String  faceImg;

    /**
     * 手机号码
     */
    @ApiModelProperty(value="曾用手机号码")
    private String oldPhoneNumber;
}
