package com.sunyard.woopay.service.account.builder;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/19 12:55
 */
public class AmtTradeAcctReqDtoBuilder extends AmtTradeAcctReqDto {

    private AmtTradeAcctReqDtoBuilder() {
        super();
    }

    public static AmtTradeAcctReqDtoBuilder instance() {
        return new AmtTradeAcctReqDtoBuilder();
    }

    @ApiModelProperty(value = "账务类型：01-支付 02-退款 03-分账 04-提现 05-充值")
    public AmtTradeAcctReqDtoBuilder acctType(String acctType) {
        this.setAcctType(acctType);
        return this;
    }

    @ApiModelProperty(value = "电子账户号")
    public AmtTradeAcctReqDtoBuilder acctNo(String acctNo) {
        this.setAcctNo(acctNo);
        return this;
    }

    @ApiModelProperty(value = "电子账簿号")
    public AmtTradeAcctReqDtoBuilder bookNo(String bookNo) {
        this.setBookNo(bookNo);
        return this;
    }

    @ApiModelProperty(value = "交易场景")
    public AmtTradeAcctReqDtoBuilder trxScenes(String trxScenes) {
        this.setTrxScenes(trxScenes);
        return this;
    }

    @ApiModelProperty(value = "订单编号")
    public AmtTradeAcctReqDtoBuilder orderId(String orderId) {
        this.setOrderId(orderId);
        return this;
    }

    @ApiModelProperty(value = "记账金额")
    public AmtTradeAcctReqDtoBuilder acctAmt(String acctAmt) {
        this.setAcctAmt(acctAmt);
        return this;
    }

    public AmtTradeAcctReqDto build() {
        return BeanUtils.copyProperties(this, AmtTradeAcctReqDto.class);
    }
}
