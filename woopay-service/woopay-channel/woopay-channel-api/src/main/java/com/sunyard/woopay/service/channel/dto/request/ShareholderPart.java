package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName ShareholderPart
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 16:37
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "控股人域")
public class ShareholderPart {

    @ApiModelProperty(value = "控股股东姓名")
    private String shareholderName;
    @ApiModelProperty(value = "控股股东证件类型")
    private String shCredentialType;
    @ApiModelProperty(value = "控股股东证件号码")
    private String shCredentialNumber;
    @ApiModelProperty(value = "控股股东证件发证日")
    private String shPersonIssDate;
    @ApiModelProperty(value = "控股股东证件有效期")
    private String shPersonExpiryDate;
}
