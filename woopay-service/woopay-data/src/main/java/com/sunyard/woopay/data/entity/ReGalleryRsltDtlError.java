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
import springfox.documentation.spring.web.json.Json;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通道对账异常结果明细表
 *
 * @author li.xiang
 * @date 2022-03-04 10:48:27
 */
@Data
@TableName("re_gallery_rslt_dtl_error")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "通道对账异常结果明细表")
public class ReGalleryRsltDtlError extends Model<ReGalleryRsltDtlError> {

    private static final long serialVersionUID = 1L;

    /**
     * 通道对账异常编号
     */
    @TableId
    @ApiModelProperty(value="通道对账异常编号")
    private String galleryDtlErrId;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="通道编号")
	private String galleryId;

    /**
     * 对账进度编号
     */
    @ApiModelProperty(value="对账进度编号")
    private String processId;

	/**
	 * 对账日期
	 */
	@ApiModelProperty(value="对账日期")
	private String reconDate;

	/**
	 * 账单日期
	 */
	@ApiModelProperty(value="账单日期")
	private String billDate;

    /**
     * 节点编号
     */
    @ApiModelProperty(value="节点编号")
    private String nodeId;

    /**
     * 订单号
     */
    @ApiModelProperty(value="订单号")
    private String orderId;

    /**
     * 订单类别：00-支付、01-退款、02-充值、03-提现、04分账、05放款  06 还款
     */
    @ApiModelProperty(value="订单类别：00-支付、01-退款、02-充值、03-提现、04分账、05放款  06 还款")
    private String orderType;

    /**
     * 分账类型：订单类别为分账类型时必填，00 平台服务费 01 商户退款备付金 02 资方放款03 营销放款04 退商户 05 退资方 06 退营销
     */
    @ApiModelProperty(value="分账类型：订单类别为分账类型时必填，00 平台服务费 01 商户退款备付金 02 资方放款03 营销放款04 退商户 05 退资方 06 退营销")
    private String splitType;

    /**
     * 源通道数据
     */
	@TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value="源通道数据")
    private Object srcGalleryData;

    /**
     * 目标通道数据
     */
	@TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value="目标通道数据")
    private Object trgtGalleryData;

    /**
     * 对账状态
     */
    @ApiModelProperty(value="对账状态")
    private String reconStatus;

    /**
     * 对账描述
     */
    @ApiModelProperty(value="对账描述")
    private String reconMsg;

    /**
     * 差错类型：00 我方多 01 他方多 02 不一致
     */
    @ApiModelProperty(value="差错类型：00 我方多 01 他方多 02 不一致")
    private String missType;

    /**
     * 处理状态：00 待处理 01 处理中 02 处理成功 03 处理失败
     */
    @ApiModelProperty(value="处理状态：00 待处理 01 处理中 02 处理成功 03 处理失败")
    private String handlerStatus;

    /**
     * 处理人
     */
    @ApiModelProperty(value="处理人")
    private String handlerUser;

    /**
     * 处理方式：00 人工 01 自动
     */
    @ApiModelProperty(value="处理方式：00 人工 01 自动")
    private String handlerMode;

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
