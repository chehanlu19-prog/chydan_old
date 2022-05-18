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
 * 资方模板表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:16
 */
@Data
@TableName("contract_templet_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "资方模板表")
public class ContractTempletInfo extends Model<ContractTempletInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId
    @ApiModelProperty(value="id")
    private Integer id;

    /**
     * 资方id
     */
    @ApiModelProperty(value="资方id")
    private String funderId;

    /**
     * 资方名称
     */
    @ApiModelProperty(value="资方名称")
    private String funderName;

    /**
     * 模板id
     */
    @ApiModelProperty(value="模板id")
    private String templetId;

    /**
     * 模板名称
     */
    @ApiModelProperty(value="模板名称")
    private String templetName;

    /**
     * 模板分类
     */
    @ApiModelProperty(value="模板分类")
    private String templetCategory;

    /**
     * 渠道：00-线上，01-线下
     */
    @ApiModelProperty(value="渠道：00-线上，01-线下")
    private String channelType;

    /**
     * 商品类型：00-实体，01-非实体
     */
    @ApiModelProperty(value="商品类型：00-实体，01-非实体")
    private String goodType;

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
