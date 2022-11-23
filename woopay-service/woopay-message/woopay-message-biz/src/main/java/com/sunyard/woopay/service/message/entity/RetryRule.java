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
 * 重试规则
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Data
@TableName("retry_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "重试规则")
public class RetryRule extends Model<RetryRule> {

    private static final long serialVersionUID = 1L;

    /**
     * 重试规则编号
     */
    @TableId
    @ApiModelProperty(value="重试规则编号")
    private String retryRuleId;

    /**
     * 重试规则名称
     */
    @ApiModelProperty(value="重试规则名称")
    private String retryRuleName;

    /**
     * 重试规则:N-不重试 A-固定间隔重试(指定重试次数上限及固定间隔时间) B-指定间隔重试(重试规则1,2,6,12,30) C-设置间隔公式(重试规则2^x*n, x为重试次数, n为间隔时间)
     */
    @ApiModelProperty(value="重试规则:N-不重试 A-固定间隔重试(指定重试次数上限及固定间隔时间) B-指定间隔重试(重试规则1,2,6,12,30) C-设置间隔公式(重试规则2^x*n, x为重试次数, n为间隔时间)")
    private String isRetry;

    /**
     * 重试次数上限
     */
    @ApiModelProperty(value="重试次数上限")
    private Integer retryUpperLimit;

    /**
     * 重试规则
     */
    @ApiModelProperty(value="重试规则")
    private String retryRule;

    /**
     * 自定义数据
     */
    @ApiModelProperty(value="自定义数据")
    private String metaData;

}
