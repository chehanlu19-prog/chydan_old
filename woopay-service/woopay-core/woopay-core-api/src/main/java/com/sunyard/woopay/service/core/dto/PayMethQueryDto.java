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
 * @description: 查询支付方式Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 14:34
 **/
@Data
@ApiModel(value = "查询支付方式Dto")
public class PayMethQueryDto implements ApiReqContentDto, Serializable {

    @ApiModelProperty(value = "机构号",required = true)
    private String organId;

    @ApiModelProperty(value = "类型(平台-P 商户-M)",required = true)
    private String type;

    @ApiModelProperty(value = "客户编号")
    private String customerId;

    @Override
    public void validateParam() {
        if(StringUtils.isEmpty(this.organId)){
            throw new ParamValidateMissException(ApiError.LACK_ORGAN_ID);
        }
        if(StringUtils.isEmpty(this.type)){
            throw new ParamValidateMissException(ApiError.LACK_TYPE);
        }
    }
}
