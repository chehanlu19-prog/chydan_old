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
 * 对账任务
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "对账任务请求DTO")
public class BoaTaskResponseDto implements Serializable {


    /**
     * 对账受理结果
     */
    @ApiModelProperty(value = "对账任务受理结果, S-成功 F-失败")
    private String result;

    /**
     * 对账受理结果描述
     */
    @ApiModelProperty(value = "对账任务受理结果描述")
    private String resultMsg;

//    /**
//     * 对账任务编号
//     */
//    @ApiModelProperty(value="对账任务编号")
//    private String taskId;

    /**
     * 已受理
     * @return
     */
    public static BoaTaskResponseDto ok() {
        return new BoaTaskResponseDto("S", "对账任务已受理");
    }

    /**
     * 未受理
     * @return
     */
    public static BoaTaskResponseDto failed() {
        return new BoaTaskResponseDto("F", "对账任务未能受理");
    }
}
