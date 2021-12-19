package com.sunyard.woopay.data.builder;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.po.ElecBookPo;

import java.time.LocalDateTime;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/18 10:21
 */
public class OrderLogGalleryBuilder extends OrderLogGallery {

    private OrderLogGalleryBuilder() {
        super();
    }

    private static OrderLogGalleryBuilder instance() {
        return new OrderLogGalleryBuilder();
    }

    public static OrderLogGalleryBuilder init(OrderLogFund orderLogFund, ElecBookPo elecBookPo) {
        OrderLogGalleryBuilder builder = instance();
        builder.setOrderId(orderLogFund.getOrderId());
        builder.setOrderType("02");
        builder.setPyerId(elecBookPo.getOutUserId());
        builder.setPyerName(elecBookPo.getAcctName());
        builder.setPyeeNo(orderLogFund.getBlngSrcId());
        builder.setPyeeId(elecBookPo.getOutUserId());
        builder.setPyeeName(elecBookPo.getAcctName());
        builder.setAmt(orderLogFund.getActionAmt());
        // 1 待支付、2 支付中、3 已支付、4支付失败 5 已记账
        builder.setTrxStatus("1");
        LocalDateTime now = LocalDateTime.now();
        builder.setCreatedTime(now);
        builder.setUpdatedTime(now);
        builder.setDeletedFlag("0");
        return builder;
    }

    public OrderLogGallery build() {
        return BeanUtils.copyProperties(this, OrderLogGallery.class);
    }
}
