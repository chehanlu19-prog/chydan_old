package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotContainChinese;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 实名认证信息Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 11:08
 **/
@Data
@ApiModel(value = "实名认证信息Dto")
public class AuthInfo implements ApiReqContentDto, Serializable {

	@NotNull
    @ApiModelProperty(value = "姓名",required = true)
    private String name;

	@NotNull
	@NotContainChinese
    @ApiModelProperty(value = "证件号码",required = true)
    private String idNo;

	@NotNull
	@MaxLength(value = 11)
    @ApiModelProperty(value = "手机号码",required = true)
    private String phoneNumber;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
    }
}
