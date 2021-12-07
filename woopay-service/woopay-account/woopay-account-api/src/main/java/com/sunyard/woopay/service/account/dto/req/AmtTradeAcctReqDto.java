package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 资金记账
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "资金记账请求DTO")
public class AmtTradeAcctReqDto implements Serializable,Validate {

    @ApiModelProperty(value="账务类型：01-支付 02-退款 03-分账 04-提现 05-充值")
    private String acctType;

    @ApiModelProperty(value="电子账户号")
    private String acctNo;

    @ApiModelProperty(value="电子账簿号")
    private String bookNo;

    @ApiModelProperty(value="交易场景")
    private String trxScenes;

    @ApiModelProperty(value="订单编号")
    private String orderId;

    @ApiModelProperty(value="记账金额")
    private String acctAmt;

    @ApiModelProperty(value="金额类型：01-可用余额 02-冻结余额")
    private String acctAmtType;

    @ApiModelProperty(value="备注")
    private String remark;

    @ApiModelProperty(value="备用1")
    private String reserve1;

    @ApiModelProperty(value="备用2")
    private String reserve2;

    @ApiModelProperty(value="备用3")
    private String reserve3;

    @ApiModelProperty(value="备用4")
    private Object reserve4;

    @Override
    public void validateParam() {
        // TODO 参数校验

    }
}