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
 * 企业电子签章信息表
 *
 * @author pigx code generator
 * @date 2022-03-28 17:34:33
 */
@Data
@TableName("acct_eseal_ent_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "企业电子签章信息表")
public class AcctEsealEntInfo extends Model<AcctEsealEntInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private Long id;

    /**
     * 企业类型
     */
    @ApiModelProperty(value="企业类型")
    private String userType;

    /**
     * 用户编号
     */
    @ApiModelProperty(value="用户编号")
    private String userId;

    /**
     * 注册申请证书账号
     */
    @ApiModelProperty(value="注册申请证书账号")
    private String applyId;

    /**
     * 证书编号
     */
    @ApiModelProperty(value="证书编号")
    private String certId;

    /**
     * 证书主题，即该证书代表的个人或企业的名称等信息
     */
    @ApiModelProperty(value="证书主题，即该证书代表的个人或企业的名称等信息")
    private String subjectDn;

    /**
     * 颁发机构
     */
    @ApiModelProperty(value="颁发机构")
    private String issuerDn;

    /**
     * 有效期开始时间
     */
    @ApiModelProperty(value="有效期开始时间")
    private String certStartTime;

    /**
     * 有效期截止时间
     */
    @ApiModelProperty(value="有效期截止时间")
    private String certStopTime;

    /**
     * 吊销日期
     */
    @ApiModelProperty(value="吊销日期")
    private String certRevokedTime;

    /**
     * 吊销原因
     */
    @ApiModelProperty(value="吊销原因")
    private String certRevokedReason;

    /**
     * 申请状态码
     */
    @ApiModelProperty(value="申请状态码")
    private String applyStatus;

    /**
     * 电子签章文件id
     */
    @ApiModelProperty(value="电子签章文件id")
    private String esealFileId;

    /**
     * 下载状态
     */
    @ApiModelProperty(value="下载状态")
    private String downloadStatus;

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
