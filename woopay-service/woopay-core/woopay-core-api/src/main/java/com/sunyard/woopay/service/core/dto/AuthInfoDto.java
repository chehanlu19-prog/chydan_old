package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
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
public class AuthInfoDto implements ApiReqContentDto, Serializable {

    @ApiModelProperty(value = "姓名",required = true)
    private String name;

    @ApiModelProperty(value = "证件号码",required = true)
    private String idNo;

    @ApiModelProperty(value = "手机号码",required = true)
    private String phoneNumber;

    @Override
    public void validateParam() {
        if(StringUtils.isEmpty(this.name)){
            throw new ParamValidateMissException(ApiError.LACK_NAME);
        }
        if(StringUtils.isEmpty(this.idNo)){
            throw new ParamValidateMissException(ApiError.LACK_ID_NO);
        }
        if(StringUtils.isEmpty(this.phoneNumber)){
            throw new ParamValidateMissException(ApiError.LACK_PHONE_NUMBER);
        }
    }
}
