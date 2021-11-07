package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 绑定账户信息
 * Created by Administrator on 2021/3/24 0024.
 */
@Getter
@Setter
@ApiModel(value = "绑定账户信息")
public class SettleAcctInfo {

    /**
     * 账户类型
     */
    @ApiModelProperty(value = "账户类型")
    private String type;

    /**
     * 开户银行编码
     */
    @ApiModelProperty(value = "开户银行编码")
    private String bankCode;

    /**
     * 开户名称
     */
    @ApiModelProperty(value = "开户名称")
    private String name;

    /**
     * 开户银行省市编码
     */
    @ApiModelProperty(value = "开户银行省市编码")
    private String bankAddressCode;

    /**
     * 银行账号
     */
    @ApiModelProperty(value = "银行账号")
    private String bankAcctNo;

    /**
     * 开户银行联行号
     */
    @ApiModelProperty(value = "开户银行联行号")
    private String bankBranchCode;
}
