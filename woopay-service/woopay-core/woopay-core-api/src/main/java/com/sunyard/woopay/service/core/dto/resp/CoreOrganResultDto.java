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

package com.sunyard.woopay.service.core.dto.resp;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 机构信息
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:29
 */
@Data
@ApiModel
public class CoreOrganResultDto extends Model<CoreOrganResultDto> {

    @ApiModelProperty(value="机构编号")
    private String organId;

	@ApiModelProperty(value="机构名称")
	private String organName;

    @ApiModelProperty(value="机构主体名称")
    private String userName;

    @ApiModelProperty(value="地址")
    private String address;

	@ApiModelProperty(value="电话")
	private String phoneNumber;

	@ApiModelProperty(value="统一社会信息代码")
	private String unifiedSocialCreditCode;

	@ApiModelProperty(value = "经办人姓名")
	private String consigneeName;

	@ApiModelProperty(value = "经办人证件类型：0-身份证")
	private String consigneeCredentialType;

	@ApiModelProperty(value = "经办人证件号码")
	private String consigneeCredentialNumber;

	@ApiModelProperty(value = "经办人手机号码")
	private String consigneeContactNumber;
}
