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

package com.sunyard.woopay.service.recon.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 对账单生成响应DTO
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "对账单生成响应DTO")
public class BillCreateResponseDto implements Serializable {

    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String boaDate;

    /**
     * 业务系统id
     */
    @ApiModelProperty(value="业务系统id")
    private String bizSysId;

    /**
     * 处理结果
     */
    @ApiModelProperty(value = "处理结果, S-成功 F-失败")
    private String result;

    /**
     * 处理结果结果描述
     */
    @ApiModelProperty(value = "处理结果结果描述")
    private String resultMsg;

    /**
     * 受理成功
     * @return
     */
    public static BillCreateResponseDto ok(String boaDate, String bizSysId) {
        return new BillCreateResponseDto(boaDate, bizSysId,"S", "受理成功");
    }

    /**
     * 受理失败
     * @return
     */
    public static BillCreateResponseDto failed(String boaDate, String bizSysId) {
        return new BillCreateResponseDto(boaDate, bizSysId,"F", "受理失败");
    }

}
