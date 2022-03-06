package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 用户授信结果Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:27
 **/
@Data
@ApiModel(value = "用户授信结果Dto")
public class UserQuotaResultDto extends ApiRespContentDto implements Serializable {

    @ApiModelProperty(value = "授信额度(两位小数)")
    private String defaultQuota;

    @ApiModelProperty(value = "可用额度(两位小数)")
    private String usableQuota;

/*	@ApiModelProperty(value = "是否可支付(是-Y,否-N) 有订单号时，该值必须返回")
	private String allowPay;

    @ApiModelProperty(value = "是否可分期(是-Y,否-N)")
    private String canStage;*/
}
