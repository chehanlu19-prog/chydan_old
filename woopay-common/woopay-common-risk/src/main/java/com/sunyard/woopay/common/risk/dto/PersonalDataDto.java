package com.sunyard.woopay.common.risk.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:风控各产品私有数据
 * @author: ali.lv
 * @create: 2021/12/6 3:07 下午
 **/
@Data
public class PersonalDataDto {
    @ApiModelProperty("商户号")
    private String merchantId;

}
