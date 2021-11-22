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
 * @description: 客户信息同步DTO
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:41
 **/
@ApiModel(value = "客户信息同步")
@Data
public class CustomerSyncDto implements ApiReqContentDto, Serializable {

    @ApiModelProperty(value = "客户号", required = true)
    private String customerId;

    @ApiModelProperty(value = "客户姓名",required = true)
    private String customerName;

    @ApiModelProperty(value = "手机号码",required = true)
    private String phoneNumber;

    @ApiModelProperty(value = "客户在woopay小程序的唯一识别号")
    private String unionId;

    @ApiModelProperty(value = "扩展字段")
    private String ext;

    @Override
    public void validateParam() {
        if(StringUtils.isEmpty(this.customerId)){
            throw new ParamValidateMissException(ApiError.LACK_CUSTOMER_ID);
        }
        if(StringUtils.isEmpty(this.customerName)){
            throw new ParamValidateMissException(ApiError.LACK_PHONE_NAME);
        }
        if(StringUtils.isEmpty(this.phoneNumber)){
            throw new ParamValidateMissException(ApiError.LACK_PHONE_NUMBER);
        }
    }
}
