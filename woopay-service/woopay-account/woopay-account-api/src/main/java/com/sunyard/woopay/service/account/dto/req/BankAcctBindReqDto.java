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

package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 银行账户绑定信息表
 *
 * @author pigx code generator
 * @date 2022-01-18 19:23:37
 */
@Data
@ApiModel(value = "绑定银行账户列表信息查询请求")
public class BankAcctBindReqDto implements Validate {

    private static final long serialVersionUID = 1L;

    /**
     * 所属源类型：M-商户 P-平台 F-资方 I-个人
     */
    @NotNull
    @ApiModelProperty(value = "所属源类型：M-商户 P-平台 F-资方 I-个人")
    private String blngSrcTp;

    /**
     * 所属源编号：机构编号或客户编号
     */
    @NotNull
    @ApiModelProperty(value = "所属源编号：机构编号或客户编号")
    private String blngSrcId;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}
