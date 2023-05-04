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
 * 门店信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:29
 */
@Data
@ApiModel(value = "门店信息传输对象")
@EqualsAndHashCode(callSuper = true)
public class CoreStoreInfo extends Model<CoreStoreInfo> {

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
    private String organId;

    /**
     * 部门编号
     */
    @ApiModelProperty(value="部门编号")
    private String deptId;

    /**
     * 门店编号
     */
    @ApiModelProperty(value="门店编号")
    private String storeId;

    /**
     * 门店名称
     */
    @ApiModelProperty(value="门店名称")
    private String storeName;

    /**
     * 门店地址
     */
    @ApiModelProperty(value="门店地址")
    private String storeAddr;

    /**
     * 门店电话
     */
    @ApiModelProperty(value="门店电话")
    private String storePhone;

    /**
     * 门店联系人
     */
    @ApiModelProperty(value="门店联系人")
    private String contactPerson;

    /**
     * 门店联系人手机号
     */
    @ApiModelProperty(value="门店联系人手机号")
    private String contactPersonPhone;

    /**
     * 状态：00-正常 01-关闭
     */
    @ApiModelProperty(value="状态：00-正常 01-关闭")
    private String status;

    /**
     * 删除标记：0 正常 1 删除
     */
    @ApiModelProperty(value="删除标记：0 正常 1 删除")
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
	 * 静态码标记 0-未生成 1-已生成
	 */
	@ApiModelProperty(value = "静态码标记 0-未生成 1-已生成")
	private String staticCodeFlag;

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
}
