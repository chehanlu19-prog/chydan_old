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
import com.sunyard.woopay.common.core.annotation.MatchPatternList;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import com.sunyard.woopay.common.core.constant.enums.OrganStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 机构信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 14:32:48
 */
@Data
@TableName("core_organ_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "机构信息表")
public class CoreOrganInfo extends Model<CoreOrganInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String organId;
    /**
     * 类型
     */
    @ApiModelProperty(value="类型 M-商户 P-平台 F-资方")
    private String type;
    /**
     * 名称
     */
    @ApiModelProperty(value="名称")
	@MaxLength(128)
    private String name;
    /**
     * 级别
     */
    @ApiModelProperty(value="级别")
    private String level;
    /**
     * 星级
     */
    @ApiModelProperty(value="星级")
    private String starLevel;
    /**
     * 唯一识别号
     */
    @ApiModelProperty(value="唯一识别号")
	@RangeLength(min = 32,max = 32)
    private String uniqueId;
    /**
     * 联系人
     */
    @ApiModelProperty(value="联系人")
	@MaxLength(50)
    private String contactPerson;
    /**
     * 联系人手机号
     */
    @ApiModelProperty(value="联系人手机号")
	@RangeLength(min = 11, max = 14)
	//@Pattern(regexp = "^[1][3,4,5,6,7,8,9][0-9]{9}$", message = "手机号格式有误")
	@MatchPatternList(regexp = {Regulars.regEx5, Regulars.regEx6}, matchAll = false)
    private String contactPersonPhone;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;

    /**
     * 开户状态
     */
    @ApiModelProperty(value="开户状态 0-未开户，1-已开户")
    private String acctStatus;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记 0-未删除，1-删除")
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

	/**
	 * 用户类型
	 */
	@ApiModelProperty(value="用户类型：01-个体工商户 00-企业用户")
	private String userType;

	/**
	 * 卡片编号
	 */
	@ApiModelProperty(value="卡片编号")
	private Long cardId;

	/**
	 * 内容库编号
	 */
	@ApiModelProperty(value="内容库编号")
	private Long contentLibraryId;

	/**
	 * 静态二维码路径
	 */
	@ApiModelProperty(value="静态二维码路径")
	private String staticCodeUrl;

	public boolean isNormelStatus() {
		if (OrganStatusEnum.NORMAL.getStatus().equals(this.status)) {
			return true;
		}
		return false;
	}

	public boolean isMerchantType() {
		if (OrganTypeEnum.MERCHANT.getType().equals(this.type)) {
			return true;
		}
		return false;
	}

	public boolean isFunderType() {
		if (OrganTypeEnum.FUNDER.getType().equals(this.type)) {
			return true;
		}
		return false;
	}

	public boolean isPlatFormType() {
		if (OrganTypeEnum.PLATFORM.getType().equals(this.type)) {
			return true;
		}
		return false;
	}
    }


