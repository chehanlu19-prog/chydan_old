package com.sunyard.woopay.service.core.dto;

import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.core.dto.req.CapitalLogCreateReqDto;
import com.kuye.chydan.service.order.dto.OrderLogFundDto;
import com.kuye.chydan.service.order.dto.req.account.ElecBookPo;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.data.entity.OrderLogFund;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/18 11:19
 */
public class CapitallogCreateReqDtoBuilder extends CapitalLogCreateReqDto {
    private CapitallogCreateReqDtoBuilder() {
        super();
    }

    public static CapitallogCreateReqDtoBuilder instance() {
        return new CapitallogCreateReqDtoBuilder();
    }

    public static CapitallogCreateReqDtoBuilder initRecharge(OrderLogFund orderLogFund, ElecBookPo elecBookPo) {
        CapitallogCreateReqDtoBuilder builder = instance();
        builder.setTradeNo(orderLogFund.getOrderId());
        builder.setTradeType("RECHARGE");
        builder.setUserId(orderLogFund.getBlngSrcId());
        builder.setUserType(orderLogFund.getBlngSrcTp());
        builder.setPayeeAcctNo(elecBookPo.getOutUserId());
        builder.setPayeeName(elecBookPo.getAcctName());
        builder.setAmount(orderLogFund.getActionAmt());
        return builder;
    }

    public CapitalLogCreateReqDto build() {
        return BeanUtils.copyProperties(this, CapitalLogCreateReqDto.class);
    }

    public static CapitallogCreateReqDtoBuilder initWithdraw(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
        CapitallogCreateReqDtoBuilder builder = instance();
        builder.setTradeNo(orderLogFund.getOrderId());
        builder.setTradeType("WITHDRAWAL");
        builder.setUserId(orderLogFund.getBlngSrcId());
        builder.setUserType(orderLogFund.getBlngSrcTp());
        builder.setPayerAcctNo(orderLogFund.getOutOrderId());
//        builder.setPyeeNo(orderLogFund.getBlngSrcId());
        builder.setAmount(orderLogFund.getActionAmt());
        return builder;    }
}
