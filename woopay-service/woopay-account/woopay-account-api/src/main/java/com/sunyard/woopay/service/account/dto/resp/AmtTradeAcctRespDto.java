package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 资金记账
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "资金记账响应DTO")
public class AmtTradeAcctRespDto {

    @ApiModelProperty(value="记账流水号")
    private String acctId;

    @ApiModelProperty(value="电子账户号")
    private String acctNo;

    @ApiModelProperty(value="电子账簿号")
    private String bookNo;

    @ApiModelProperty(value="订单编号")
    private String orderId;

    @ApiModelProperty(value="账务类型：01-支付 02-退款 03-提现")
    private String acctType;

    @ApiModelProperty(value="记账金额")
    private String acctAmt;

    @ApiModelProperty(value = "资金记账结果, S-成功 F-失败")
    private String result;

    @ApiModelProperty(value = "资金记账结果描述")
    private String resultMsg;
}
