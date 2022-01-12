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

package com.sunyard.woopay.service.order.dto.resp;

import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 支付方式
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:50
 */
@Data
@ApiModel(value = "支付方式")
public class CorePayMethInfo {

    /**
     * 支付方式编号
     */
    @TableId
    @ApiModelProperty(value="支付方式编号")
    private String payMethId;
    /**
     * 支付方式名称
     */
    @ApiModelProperty(value="支付方式名称")
    private String payMethName;
    }
