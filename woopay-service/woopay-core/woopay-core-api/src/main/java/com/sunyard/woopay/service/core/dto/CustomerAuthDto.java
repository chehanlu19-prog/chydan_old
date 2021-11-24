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
 * @description: 客户实名认证DTO
 * @author: jiaB.Jin
 * @create: 2021-11-22 11:06
 **/
@Data
@ApiModel(value = "客户实名认证DTO")
public class CustomerAuthDto implements ApiReqContentDto, Serializable {

    @ApiModelProperty(value = "客户号",required = true)
    private String customerId;

    @ApiModelProperty(value = "实名认证信息",required = true)
    private AuthInfo authInfo;

    @Override
    public void validateParam() {
        if(StringUtils.isEmpty(this.customerId)){
            throw new ParamValidateMissException(ApiError.LACK_CUSTOMER_ID);
        }
        if(this.authInfo ==null){
            throw new ParamValidateMissException(ApiError.LACK_AUTH_INFO);
        }
    }
}
