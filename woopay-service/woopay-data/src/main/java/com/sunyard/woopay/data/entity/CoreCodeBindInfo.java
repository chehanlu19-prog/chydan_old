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
 * 静态码绑定关系表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:25
 */
@Data
@TableName("core_code_bind_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "静态码绑定关系表")
public class CoreCodeBindInfo extends Model<CoreCodeBindInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 门店编号（门店主键）
     */
    @TableId
    @ApiModelProperty(value="门店编号（门店主键）")
    private String storeId;

    /**
     * 静态码编号（主键）
     */
    @ApiModelProperty(value="静态码编号（主键）")
    private String codeId;

    /**
     * 删除标记：0-正常 1-删除
     */
    @ApiModelProperty(value="删除标记：0-正常 1-删除")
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

}
