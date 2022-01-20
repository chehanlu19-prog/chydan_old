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
 * 银行账户绑定信息表
 *
 * @author pigx code generator
 * @date 2022-01-18 19:23:37
 */
@Data
@TableName("bank_acct_bind_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "银行账户绑定信息表")
public class BankAcctBindInfo extends Model<BankAcctBindInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String bindLogId;

    /**
     * 绑定类型：0-提现 1-快捷
     */
    @ApiModelProperty(value="绑定类型：0-提现 1-快捷")
    private String bindType;

    /**
     * 所属源类型：M-商户 P-平台 F-资方 I-个人
     */
    @ApiModelProperty(value="所属源类型：M-商户 P-平台 F-资方 I-个人")
    private String blngSrcTp;

    /**
     * 所属源编号：机构编号或客户编号
     */
    @ApiModelProperty(value="所属源编号：机构编号或客户编号")
    private String blngSrcId;

    /**
     * 所属源名称：机构名称或客户名称
     */
    @ApiModelProperty(value="所属源名称：机构名称或客户名称")
    private String blngSrcName;

    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String galleryId;

    /**
     * 银行编码
     */
    @ApiModelProperty(value="银行编码")
    private String bankId;

    /**
     * 开户行名称
     */
    @ApiModelProperty(value="开户行名称")
    private String bankName;

    /**
     * 银行账户号
     */
    @ApiModelProperty(value="银行账户号")
    private String bankAcctNo;

    /**
     * bankAcctName
     */
    @ApiModelProperty(value="bankAcctName")
    private String bankAcctName;

    /**
     * 银行预留手机号
     */
    @ApiModelProperty(value="银行预留手机号")
    private String bankPhone;

    /**
     * 卡类型：10-借记账户 20-贷记账户
     */
    @ApiModelProperty(value="卡类型：10-借记账户 20-贷记账户")
    private String cardType;

    /**
     * 0-已绑定  1-已解绑
     */
    @ApiModelProperty(value="0-已绑定  1-已解绑")
    private String bindStatus;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 最后更新时间
     */
    @ApiModelProperty(value="最后更新时间")
    private LocalDateTime updatedTime;

}
