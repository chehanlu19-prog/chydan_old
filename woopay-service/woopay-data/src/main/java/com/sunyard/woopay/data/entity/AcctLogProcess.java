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

import java.time.LocalDateTime;

/**
 * 账户开通流程表
 *
 * @author daoq.c
 * @date 2021-11-24 20:40:42
 */
@Data
@TableName("acct_log_process")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "账户开通流程表")
public class AcctLogProcess extends Model<AcctLogProcess> {
private static final long serialVersionUID = 1L;

    /**
     * 流程ID
     */
    @TableId
    @ApiModelProperty(value="流程ID")
    private String processId;
    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String galleryId;
    /**
     * 所属源类型
     */
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;
    /**
     * 所属源编号
     */
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;
    /**
     * 账户类型（01-企业，02-个体户, 03-个人）
     */
    @ApiModelProperty(value="账户类型（01-企业，02-个体户, 03-个人）")
    private String acctType;
    /**
     * 文件采集标识
     */
    @ApiModelProperty(value="文件采集标识：01-未采集，02-采集中，03-采集成功，04-采集失败")
    private String imageFileFlag;
    /**
     * 文件流水号（通道）
     */
    @ApiModelProperty(value="文件流水号（通道）")
    private String imageFileTxSn;
    /**
     * 绑卡标识
     */
    @ApiModelProperty(value="绑卡标识：01-未绑卡，02-绑卡中，03-绑卡成功，04-绑卡失败")
    private String bindCardFlag;
    /**
     * 绑定银行账户流水号（通道）
     */
    @ApiModelProperty(value="绑定银行账户流水号（通道）")
    private String bindCardTxSn;
    /**
     * 开户标识
     */
    @ApiModelProperty(value="开户标识：01-未开户，02-开户中，03-开户成功，04-开户失败")
    private String openFlag;
    /**
     * 签约标识
     */
    @ApiModelProperty(value="签约标识：01-未签约，02-签约中，03-签约成功，04-签约失败")
    private String signFlag;
    /**
     * 进件标识
     */
    @ApiModelProperty(value="进件标识：01-未进件，02-进件中，03-进件成功，04-进件失败")
    private String applyFlag;
    /**
     * 账户状态
     */
    @ApiModelProperty(value="账户状态")
    private String status;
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
