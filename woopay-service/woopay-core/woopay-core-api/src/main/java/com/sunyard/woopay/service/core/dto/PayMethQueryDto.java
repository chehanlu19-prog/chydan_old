package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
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

	@NotNull
    @ApiModelProperty(value = "机构号",required = true)
    private String organId;

	@NotNull
    @ApiModelProperty(value = "类型(平台-P 商户-M)",required = true)
    private String type;

	@NotNull
	@ApiModelProperty(value = "收单通道编号",required = true)
	private String galleryId;

	@NotNull
	@ApiModelProperty(value = "支付渠道", required = true)
	private String payChannel;

    @ApiModelProperty(value = "客户编号")
    private String customerId;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
    }
}
