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
 * @description: 客户人脸识别Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 11:15
 **/

@Data
@ApiModel(value = "客户人脸识别Dto")
public class CustomerFaceDto implements ApiReqContentDto, Serializable {

	@NotNull
	@MaxLength(value = 64)
	@NotContainChinese
    @ApiModelProperty(value = "客户号", required = true)
    private String customerId;

    @ApiModelProperty(value = "人脸信息",required = true)
    private String faceInfo;


    @ApiModelProperty(value = "E证通token",required = true)
    private String eidToken;

    @ApiModelProperty(value = "订单号：支付链路传")
    private String orderId;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
