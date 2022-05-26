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

package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 扩展信息Dto
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:29
 */
@Data
@ApiModel
public class OrganExpendInfoQueryDto implements BaseReqContentDto {

	@NotNull
	@ApiModelProperty("机构id")
	private String organId;

	@NotNull
	@ApiModelProperty("类型")
	private String paramName;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
