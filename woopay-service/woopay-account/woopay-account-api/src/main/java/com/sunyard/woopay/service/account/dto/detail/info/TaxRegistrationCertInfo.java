package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 税务登记证
 * Created by Administrator on 2021/3/24 0024.
 */
@Getter
@Setter
@ApiModel(value = "税务登记证")
public class TaxRegistrationCertInfo {

    /**
     * 税务登记证照片
     */
    @ApiModelProperty(value = "税务登记证照片")
    private String copy;

    /**
     * 税务登记号
     */
    @ApiModelProperty(value = "税务登记号")
    private String number;
}
