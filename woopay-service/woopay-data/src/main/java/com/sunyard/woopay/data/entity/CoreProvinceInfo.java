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

import java.time.LocalDateTime;

/**
 * 省份信息表
 *
 * @author pigx code generator
 * @date 2022-08-15 10:43:40
 */
@Data
@TableName("core_province_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "省份信息表")
public class CoreProvinceInfo extends Model<CoreProvinceInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId
    @ApiModelProperty(value="自增主键")
    private Long id;

    /**
     * 编号
     */
    @ApiModelProperty(value="编号")
    private Integer number;

    /**
     * 城市
     */
    @ApiModelProperty(value="城市")
    private String area;

	/**
	 * 城市
	 */
	@ApiModelProperty(value="级别")
	private String level;

	/**
	 * 城市
	 */
	@ApiModelProperty(value="是否撤销")
	private String cancelFlag;

    /**
     * 拓展信息
     */
    @ApiModelProperty(value="拓展信息")
    private String extInfo;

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
