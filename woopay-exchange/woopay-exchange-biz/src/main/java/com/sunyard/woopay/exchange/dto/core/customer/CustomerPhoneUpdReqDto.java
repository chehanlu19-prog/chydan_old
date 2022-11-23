package com.sunyard.woopay.exchange.dto.core.customer;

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
 * @description: 查询客户信息Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 11:20
 **/
@Data
@ApiModel(value = "客户修改手机号Dto")
public class CustomerPhoneUpdReqDto implements ApiReqContentDto, Serializable {

    @ApiModelProperty(value = "客户号", required = true)
	@NotNull
	@MaxLength(value = 64)
	@NotContainChinese
    private String customerId;

    @NotNull
    @MaxLength(value = 11)
    @ApiModelProperty(value = "手机号码",required = true)
    private String phoneNumber;

    @NotNull
    @ApiModelProperty(value = "人脸信息",required = true)
    private String faceInfo;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
    }
}
