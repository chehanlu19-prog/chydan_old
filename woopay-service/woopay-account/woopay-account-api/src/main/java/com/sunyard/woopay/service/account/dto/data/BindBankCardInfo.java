package com.sunyard.woopay.service.account.dto.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 绑定银行账户信息
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "绑定银行卡账户信息")
public class BindBankCardInfo {

    @ApiModelProperty(value = "绑定银行 ID")
    private String bankCode;
    @ApiModelProperty(value = "绑定银行名称")
    private String bankName;
    @ApiModelProperty(value = "银行账户名称")
    private String name;
    @ApiModelProperty(value = "银行账户号")
    private String bankAcctNo;
    @ApiModelProperty(value = "人民银行联行号")
    private String bankBranchCode;
    @ApiModelProperty(value = "分支行名称")
    private String bankBranchName;
    @ApiModelProperty(value = "银行卡预留手机号码")
    private String bankPhoneNumber;
    @ApiModelProperty(value = "省份")
    private String province;
    @ApiModelProperty(value = "城市")
    private String city;
}
