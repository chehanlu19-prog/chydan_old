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

package com.sunyard.woopay.service.order.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 业务系统信息表
 *
 * @author wd
 * @date 2021-04-16 10:40:36
 */
@Data
@TableName("fee_biz_user_conf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统信息表")
public class FeeBizUserConf extends Model<FeeBizUserConf> {
private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId
    @ApiModelProperty(value="主键id")
    private String id;
    /**
     * 业务用户号
     */
    @ApiModelProperty(value="业务用户号")
    private String bizUsrId;
    /**
     * 手续费类型
     */
    @ApiModelProperty(value="手续费类型")
    private String type;
    /**
     * 计费公式
     */
    @ApiModelProperty(value="计费公式")
    private String formula;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String rate;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
    /**
     * 状态：N-正常 C-关闭 D-删除
     */
    @ApiModelProperty(value="状态：N-正常 C-关闭 D-删除")
    private String status;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime crtTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updTime;

    /**
     * 业务系统ID
     */
    @ApiModelProperty(value="业务系统ID")
    private String bizSysId;

    /**
     * 费项
     */
    @ApiModelProperty(value="费项")
    private String feeType;
    }
