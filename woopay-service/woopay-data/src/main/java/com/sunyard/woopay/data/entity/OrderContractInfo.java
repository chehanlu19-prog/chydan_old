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

import com.baomidou.mybatisplus.annotation.IdType;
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
 * 合同订单表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:16
 */
@Data
@TableName("order_contract_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "合同订单表")
public class OrderContractInfo extends Model<OrderContractInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 订单ID
     */
    @ApiModelProperty(value="订单ID")
    private String orderId;

    /**
     * 外部订单ID
     */
    @ApiModelProperty(value="外部订单ID")
    private String outOrderId;

    /**
     * 分期合同ID
     */
    @ApiModelProperty(value="分期合同ID")
    private String tsContractId;

    /**
     * 分期合同名称
     */
    @ApiModelProperty(value="分期合同名称")
    private String tsContractName;

    /**
     * 分期合同状态:01-签署中,02-已完成,03-签署失败
     */
    @ApiModelProperty(value="分期合同状态:01-签署中,02-已完成,03-签署失败")
    private String tsContractStatus;

    /**
     * 分期合同生效日期
     */
    @ApiModelProperty(value="分期合同生效日期")
    private LocalDateTime tsValidDate;

    /**
     * 分期合同失效日期
     */
    @ApiModelProperty(value="分期合同失效日期")
    private LocalDateTime tsInvalidDate;

    /**
     * 分期合同文件编号
     */
    @ApiModelProperty(value="分期合同文件编号")
    private String tsContractFileId;

    /**
     * 分期合同文件名称
     */
    @ApiModelProperty(value="分期合同文件名称")
    private String tsContractFileName;

    /**
     * 分期合同文件桶名
     */
    @ApiModelProperty(value="分期合同文件桶名")
    private String tsBucketName;

    /**
     * 分期合同下载状态：01未下载,02已下载
     */
    @ApiModelProperty(value="分期合同下载状态：01未下载,02已下载")
    private String tsDownloadType;

    /**
     * 分期合同下载错误描述
     */
    @ApiModelProperty(value="分期合同下载错误描述")
    private String tsDownloadErrDesc;

    /**
     * 转让合同id
     */
    @ApiModelProperty(value="转让合同id")
    private String apContractId;

    /**
     * 转让合同名称
     */
    @ApiModelProperty(value="转让合同名称")
    private String apContractName;

    /**
     * 转让合同状态:01-签署中,02-已完成,03-签署失败
     */
    @ApiModelProperty(value="转让合同状态:01-签署中,02-已完成,03-签署失败")
    private String apContractStatus;

    /**
     * 转让合同生效日期
     */
    @ApiModelProperty(value="转让合同生效日期")
    private LocalDateTime apValidDate;

    /**
     * 转让合同失效日期
     */
    @ApiModelProperty(value="转让合同失效日期")
    private LocalDateTime apInvalidDate;

    /**
     * 转让合同文件id
     */
    @ApiModelProperty(value="转让合同文件id")
    private String apContractFileId;

    /**
     * 转让合同文件名称
     */
    @ApiModelProperty(value="转让合同文件名称")
    private String apContractFileName;

    /**
     * 转让合同桶名
     */
    @ApiModelProperty(value="转让合同桶名")
    private String apBucketName;

    /**
     * 转让合同下载状态：01未下载,02已下载
     */
    @ApiModelProperty(value="转让合同下载状态：01未下载,02已下载")
    private String apDownloadType;

    /**
     * 转让合同下载错误描述
     */
    @ApiModelProperty(value="转让合同下载错误描述")
    private String apDownloadErrDesc;

    /**
     * 资金方编号
     */
    @ApiModelProperty(value="资金方编号")
    private String funderId;

    /**
     * 资金方
     */
    @ApiModelProperty(value="资金方")
    private String funderName;

    /**
     * 客户号
     */
    @ApiModelProperty(value="客户号")
    private String customerId;

    /**
     * 客户名称
     */
    @ApiModelProperty(value="客户名称")
    private String customerName;

    /**
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private String merchantId;

    /**
     * 商户名称
     */
    @ApiModelProperty(value="商户名称")
    private String merchantName;

    /**
     * createdTime
     */
    @ApiModelProperty(value="createdTime")
    private LocalDateTime createdTime;

    /**
     * updatedTime
     */
    @ApiModelProperty(value="updatedTime")
    private LocalDateTime updatedTime;

	/**
	 * 订单标题
	 */
	@ApiModelProperty(value="subject")
	private String subject;


}
