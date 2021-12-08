package com.sunyard.woopay.service.account.dto.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 经营者信息
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "经营者信息")
public class OperatorInfo {

    @ApiModelProperty(value = "经营者姓名")
    private String name;
    @ApiModelProperty(value = "经营者证件类型")
    private String credentialType;
    @ApiModelProperty(value = "法人证件人像面照片")
    private String copy;
    @ApiModelProperty(value = "法人证件国徽面照片")
    private String national;
    @ApiModelProperty(value = "经营者证件号码")
    private String credentialNumber;
    @ApiModelProperty(value = "经营者证件发证日,格式：yyyyMMdd")
    private String issDate;
    @ApiModelProperty(value = "经营者证件到期日,格式：yyyyMMdd")
    private String expiryDate;
    @ApiModelProperty(value = "经营者手机号码")
    private String contactNumber;
    @ApiModelProperty(value = "经营者邮箱")
    private String email;
    @ApiModelProperty(value = "经营者身份证地址")
    private String credentialAddress;
    @ApiModelProperty(value = "经营者职业")
    private String occupation;
}
