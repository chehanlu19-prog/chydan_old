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

package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 银行账户绑定信息表
 *
 * @author pigx code generator
 * @date 2022-01-18 19:23:37
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "绑定银行账户列表信息查询应答")
public class BankAcctBindRespDto {

    private static final long serialVersionUID = 1L;

    /**
     * 银行账户绑定编号
     */
    @ApiModelProperty(value = "主键")
    private String bindLogId;


    /**
     * 卡显示名称
     */
    @ApiModelProperty(value = "卡显示名称")
    private String cardName;

    @ApiModelProperty(value = "银行编号")
    private String bankId;
}
