package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 用户授信结果Dto
 * @author: hwx
 * @create: 2022-08-24 15:27
 **/
@Data
@ApiModel(value = "用户授信结果Dto")
public class UserQuotaResultDto extends ApiRespContentDto implements Serializable {

    @ApiModelProperty(value = "授信额度(两位小数)")
    private String defaultQuota;

    @ApiModelProperty(value = "可用额度(两位小数)")
    private String usableQuota;
}
