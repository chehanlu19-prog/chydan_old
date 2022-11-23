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

package com.sunyard.woopay.service.message.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 数据规则
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Data
@TableName("data_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "数据规则")
public class DataRule extends Model<DataRule> {

    private static final long serialVersionUID = 1L;

    /**
     * 数据规则编号
     */
    @TableId
    @ApiModelProperty(value="数据规则编号")
    private String dataRuleId;

    /**
     * 数据规则名称
     */
    @ApiModelProperty(value="数据规则名称")
    private String dataRuleName;

    /**
     * 数据类型:0-JSON 1-String
     */
    @ApiModelProperty(value="数据类型:0-JSON 1-String")
    private String dataType;

    /**
     * 判定成功的方式: 0-通讯 1-返回值
     */
    @ApiModelProperty(value="判定成功的方式: 0-通讯 1-返回值")
    private String judgeType;

    /**
     * 应答数据key
     */
    @ApiModelProperty(value="应答数据key")
    private String respDataKey;

    /**
     * 应答数据值, 当应答数据key对应的value相等时判断为成功
     */
    @ApiModelProperty(value="应答数据值, 当应答数据key对应的value相等时判断为成功")
    private String respDataValue;

    /**
     * 自定义数据
     */
    @ApiModelProperty(value="自定义数据")
    private String metaData;

}
