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

package com.sunyard.woopay.service.account.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 二级商户进件申请明细表
 *
 * @author hwx
 * @date 2021-03-18 10:50:32
 */
@Data
@TableName("v_merchant_apply_detail")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "二级商户进件申请明细表")
public class VMerchantApplyDetail extends Model<VMerchantApplyDetail> {
private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @ApiModelProperty(value="唯一主键")
    private String id;
    /**
     * 申请id
     */
    @ApiModelProperty(value="申请id")
    private String applyId;
    /**
     * 主体类型
     */
    @ApiModelProperty(value="主体类型")
    private String organizationType;
    /**
     * 商户简称
     */
    @ApiModelProperty(value="商户简称")
    private String shortName;
    /**
     * 营业执照信息
     */
    @ApiModelProperty(value="营业执照信息")
    private Object businessLicense;
    /**
     * 组织机构代码证
     */
    @ApiModelProperty(value="组织机构代码证")
    private Object organizationCert;
    /**
     * 税务登记证
     */
    @ApiModelProperty(value="税务登记证")
    private Object taxRegistrationCert;
    /**
     * 绑定账户信息
     */
    @ApiModelProperty(value="绑定账户信息")
    private Object settleAcct;
    /**
     * 法人证件信息
     */
    @ApiModelProperty(value="法人证件信息")
    private Object legalPersonIdCard;
    /**
     * 联系人证件信息
     */
    @ApiModelProperty(value="联系人证件信息")
    private Object contactIdCard;
    /**
     * 法人手机号
     */
    @ApiModelProperty(value="法人手机号")
    private String legalPersonMobileNumber;
    /**
     * 联系人手机号
     */
    @ApiModelProperty(value="联系人手机号")
    private String contactMobileNumber;
    /**
     * 联系人邮箱
     */
    @ApiModelProperty(value="联系人邮箱")
    private String contactEmail;
    /**
     * 企业信息
     */
    @ApiModelProperty(value="企业信息")
    private Object businessInfo;
    /**
     * 实际控制企业信息
     */
    @ApiModelProperty(value="实际控制企业信息")
    private Object holdingCompany;
    /**
     * 补充说明图片
     */
    @ApiModelProperty(value="补充说明图片")
    private String additionImgs;
    /**
     * 补充文字说明
     */
    @ApiModelProperty(value="补充文字说明")
    private String additionDesc;
    /**
     * 交易授权码
     */
    @ApiModelProperty(value="交易授权码")
    private String password;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
    }
