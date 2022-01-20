package com.sunyard.woopay.service.order.builder;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.service.order.dto.req.GalleryCreateReqDto;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/18 11:19
 */
public class GalleryCreateReqDtoBuilder extends GalleryCreateReqDto {
    private GalleryCreateReqDtoBuilder() {
        super();
    }

    public static GalleryCreateReqDtoBuilder instance() {
        return new GalleryCreateReqDtoBuilder();
    }

    public static GalleryCreateReqDtoBuilder initRecharge(OrderLogFund orderLogFund, ElecBookPo elecBookPo) {
        GalleryCreateReqDtoBuilder builder = instance();
        builder.setOrderId(orderLogFund.getOrderId());
        builder.setOrderType("02");
        builder.setPyerNo(orderLogFund.getBlngSrcId());
        builder.setPyerId(elecBookPo.getOutUserId());
        builder.setPyerName(elecBookPo.getAcctName());
        builder.setPyeeNo(orderLogFund.getBlngSrcId());
        builder.setPyeeId(elecBookPo.getOutUserId());
        builder.setPyeeName(elecBookPo.getAcctName());
        builder.setAmt(orderLogFund.getActionAmt());
        return builder;
    }

    public GalleryCreateReqDto build() {
        return BeanUtils.copyProperties(this, GalleryCreateReqDto.class);
    }

    public static GalleryCreateReqDtoBuilder initWithdraw(OrderLogFund orderLogFund) {
        GalleryCreateReqDtoBuilder builder = instance();
        builder.setOrderId(orderLogFund.getOrderId());
        builder.setOrderType("02");
        builder.setPyerNo(orderLogFund.getBlngSrcId());
        builder.setPyeeNo(orderLogFund.getBlngSrcId());
        builder.setAmt(orderLogFund.getActionAmt());
        return builder;    }
}
