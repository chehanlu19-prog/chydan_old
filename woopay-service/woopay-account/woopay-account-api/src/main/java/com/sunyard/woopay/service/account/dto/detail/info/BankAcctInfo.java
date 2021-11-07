package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 银行账户信息
 * Created by Administrator on 2021/3/24 0024.
 */
@Getter
@Setter
@ApiModel(value = "银行账户信息")
public class BankAcctInfo {

    /**
     * 提现目标银行账号
     */
    @ApiModelProperty(value = "提现目标银行账号")
    private String bankAcctNo;

    /**
     * 目标银行账号类型（1-对私银行卡， 2-对公银行账户）
     */
    @ApiModelProperty(value = "目标银行账号类型（1-对私银行卡， 2-对公银行账户）")
    private String bankAcctType;

    /**
     * 开户银行联行号
     */
    @ApiModelProperty(value = "开户银行联行号")
    private String bankBranchCode;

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
     * 银行附言
     */
    @ApiModelProperty(value = "银行附言")
    private String bankMemo;
}
