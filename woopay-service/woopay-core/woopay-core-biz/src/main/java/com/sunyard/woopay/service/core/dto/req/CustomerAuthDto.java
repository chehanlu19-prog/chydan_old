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
 * @description: 客户实名认证DTO
 * @author: jiaB.Jin
 * @create: 2021-11-22 11:06
 **/
@Data
@ApiModel(value = "客户实名认证DTO")
public class CustomerAuthDto implements ApiReqContentDto, Serializable {

	@NotNull
	@MaxLength(value = 64)
	@NotContainChinese
    @ApiModelProperty(value = "客户号",required = true)
    private String customerId;

	@NotNull
    @ApiModelProperty(value = "实名认证信息",required = true)
    private AuthInfo authInfo;

    @ApiModelProperty(value = "订单号：支付链路传")
    private String orderId;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
    }
}
