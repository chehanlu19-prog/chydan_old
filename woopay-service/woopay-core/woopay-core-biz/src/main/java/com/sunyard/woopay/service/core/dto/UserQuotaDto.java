package com.sunyard.woopay.service.core.dto;

import com.kuye.chydan.common.core.annotation.NotNull;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.DevcInfo;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 用户授信Dto
 * @author: hwx
 * @create: 2022-08-24 14:07
 **/
@Data
@ApiModel(value = "用户授信Dto")
public class UserQuotaDto implements ApiReqContentDto {

    @ApiModelProperty(value = "申请类型(客户-CUSTOMER 商户-MERCHANT)")
    private String applyType;

	@NotNull
    @ApiModelProperty(value = "用户号")
    private String userId;

    @ApiModelProperty(value = "订单号")
    private String orderId;

	@ApiModelProperty(value = "商户号")
	private String merchantId;

//    @ApiModelProperty(value = "资方编号")
//    private String funderId;

	@NotNull
	@ApiModelProperty(value = "设备信息")
	private DevcInfo devcInfo;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}
