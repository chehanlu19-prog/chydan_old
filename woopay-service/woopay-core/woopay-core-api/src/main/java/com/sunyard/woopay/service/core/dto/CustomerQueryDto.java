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
 * @description: 查询客户信息Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 11:20
 **/
@Data
@ApiModel(value = "查询客户信息Dto")
public class CustomerQueryDto implements ApiReqContentDto, Serializable {

    @ApiModelProperty(value = "客户号", required = true)
    private String customerId;

    @Override
    public void validateParam() {
        if(StringUtils.isEmpty(this.customerId)){
            throw new ParamValidateMissException(ApiError.LACK_CUSTOMER_ID);
        }
    }
}
