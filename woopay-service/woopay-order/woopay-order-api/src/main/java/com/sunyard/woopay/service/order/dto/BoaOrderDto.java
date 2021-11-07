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

package com.sunyard.woopay.service.order.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 商户线上支付流水表
 *
 * @author pigx code generator
 * @date 2021-03-03 16:39:26
 */
@Data
@ApiModel(value = "商户线上支付流水表")
public class BoaOrderDto {
private static final long serialVersionUID = 1L;

	/**
	 * 对账日期
	 */
	@ApiModelProperty(value="对账日期")
	private String boaDate;

    /**
     * 网关渠道
     */
    @ApiModelProperty(value="网关渠道")
    private String gateChnId;

    /**
     * 显示条数
     */
    @ApiModelProperty(value="显示条数")
    private Integer pageSize;

    /**
     * 当前页
     */
    @ApiModelProperty(value="当前页")
    private Integer startIndex;
}


