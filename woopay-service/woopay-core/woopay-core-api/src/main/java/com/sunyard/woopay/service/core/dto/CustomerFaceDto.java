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
 * @description: 客户人脸识别Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 11:15
 **/

@Data
@ApiModel(value = "客户人脸识别Dto")
public class CustomerFaceDto implements ApiReqContentDto, Serializable {

    @ApiModelProperty(value = "客户号", required = true)
    private String customerId;

    @ApiModelProperty(value = "人脸信息",required = true)
    private String faceInfo;

    @Override
    public void validateParam() {
        if(StringUtils.isEmpty(this.customerId)){
            throw new ParamValidateMissException(ApiError.LACK_CUSTOMER_ID);
        }
        if(StringUtils.isEmpty(this.faceInfo)){
            throw new ParamValidateMissException(ApiError.LACK_FACE_INFO);
        }
    }
}
