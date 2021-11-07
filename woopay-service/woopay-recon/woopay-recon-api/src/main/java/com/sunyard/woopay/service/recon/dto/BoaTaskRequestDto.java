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

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.recon.enums.ParamException;
import com.sunyard.woopay.service.recon.exception.BoaException;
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
public class BoaTaskRequestDto implements Serializable, Validate {

    /**
     * 事件ID
     */
    @ApiModelProperty(value="事件ID")
    private String eventId;

    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String boaDate;

    /**
     * 业务系统ID
     */
    @ApiModelProperty(value="业务系统ID")
    private String bizSysId;

    /**
     * 校验请求参数
     */
    @Override
    public void validateParam() {
        /*if(StringUtils.isEmpty(this.eventId)){
            throw new BoaException(ParamException.LACK_EVENT_ID);
        }*/
        if(StringUtils.isEmpty(this.boaDate)){
            throw new BoaException(ParamException.LACK_BOA_DATE);
        }
    }
}
