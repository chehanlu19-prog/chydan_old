package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @description: 用户授信信息查询Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 14:11
 **/
@Data
@ApiModel(value = "用户授信信息查询Dto")
public class UserQuotaQueryDto implements ApiReqContentDto, Serializable {

    @ApiModelProperty(value = "查询类型(客户-C商户-M)")
    private String queryType;

    @ApiModelProperty(value = "用户号")
    private String userId;

    @ApiModelProperty(value = "订单号")
    private String orderId;

    @Override
    public void validateParam() {
        if(StringUtils.isEmpty(this.queryType)){
            throw new ParamValidateMissException(ApiError.LACK_QUERY_TYPE);
        }
        if(StringUtils.isEmpty(this.userId)){
            throw new ParamValidateMissException(ApiError.LACK_USER_ID);
        }
    }
}
