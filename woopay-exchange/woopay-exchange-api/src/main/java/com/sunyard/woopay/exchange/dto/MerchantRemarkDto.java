package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.Validated;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 商户备用字段
 * @Author : zyf
 * @Date : 2021/12/06 14:22
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "商户备用字段 ")
public class MerchantRemarkDto {

    /**
     * 用户消费行为信息
     */
    @Validated
    @ApiModelProperty(value = "用户消费行为信息")
    private CustHstCspInfo custHstCspInfo;

    /**
     * 会员信息
     */
    @Validated
    @ApiModelProperty(value = "会员信息")
    private MbrInfo mbrInfo;
}
