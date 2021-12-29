package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @description: 用户授信Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 14:07
 **/
@Data
@ApiModel(value = "用户授信Dto")
public class UserQuotaDto implements ApiReqContentDto, Serializable {
	@NotNull
    @ApiModelProperty(value = "申请类型(客户-C 商户-M)")
    private String applyType;

	@NotNull
    @ApiModelProperty(value = "用户号")
    private String userId;

    @ApiModelProperty(value = "订单号")
    private String orderId;

    @ApiModelProperty(value = "资方编号")
    private String funderId;

	@NotNull
	@ApiModelProperty(value = "设备信息")
	private DevcInfo devcInfo;

    @Override
    public void validateParam() {
        if(StringUtils.isEmpty(this.applyType)){
            throw new ParamValidateMissException(ApiError.LACK_FUNDER_ID);
        }
        if(StringUtils.isEmpty(this.userId)){
            throw new ParamValidateMissException(ApiError.LACK_FUNDER_ID);
        }
        if(StringUtils.isEmpty(this.funderId)&&"M".equals(this.applyType)){
            throw new ParamValidateMissException(ApiError.LACK_FUNDER_ID);
        }
    }
}
