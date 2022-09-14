//package com.sunyard.woopay.exchange.service.Impl;
//
//import com.kuye.chydan.common.core.constant.R;
//import com.kuye.chydan.service.channel.dto.builder.WithdrawDtoBuilder;
//import com.kuye.chydan.service.channel.dto.request.WithDrawalDto;
//import com.kuye.chydan.service.channel.dto.response.WithDrawalResDto;
//import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
//import com.kuye.chydan.service.order.dto.OrderLogFundDto;
//import com.kuye.chydan.service.order.dto.builder.GalleryCreateReqDtoBuilder;
//import com.kuye.chydan.service.order.dto.req.GalleryCreateReqDto;
//import com.kuye.chydan.service.order.dto.req.GalleryLogUpdateReqDto;
//import com.kuye.chydan.service.order.dto.req.OrderLogFund;
//import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
//import com.kuye.chydan.service.order.dto.resp.GalleryCreateRespDto;
//import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
//import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
//import com.sunyard.woopay.common.core.constant.SecurityConstants;
//import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
//import com.sunyard.woopay.common.core.exception.UnknownException;
//import com.sunyard.woopay.common.core.util.BeanUtils;
//import com.sunyard.woopay.common.core.util.StringUtils;
//import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
//import com.sunyard.woopay.common.core.util.enums.SystemError;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Service;
//
///**
// * @author Nemo
// * @description TODO
// * @createTime 2022/1/19 21:10
// */
//
//@Service
//@Slf4j
//public class AsynWithdrawService {
//
//    @Autowired
//    private ChydanOrderFeign chydanOrderFeign;
//
//    @Autowired
//    private ChydanCpcnServiceFeign cpcnServiceFeign;
//
//    @Async
//    public void execute(OrderLogFundDto orderLogFund, BookQueryRespDto bookQueryRespDto) {
//        // 创建通道下单流水
//        GalleryCreateReqDto orderLogGallery = packOrderLogGallery(orderLogFund, bookQueryRespDto);
//        // 记录订单
//        R<com.kuye.chydan.service.order.dto.resp.GalleryCreateRespDto> r2 = chydanOrderFeign.galleryCreate(orderLogGallery);
//        if (r2.isFail()) {
//            throw new BusinessProcessFailException(OrderPayDealError.GALLERY_ORDER_RECORD_FAIL.getCode(), r2.getMsg());
//        }
//        // 组装通道报文
//        WithDrawalDto withDrawalDto = packRechargeDto(r2.getData(), orderLogGallery, orderLogFund);
//        R<WithDrawalResDto> r3 = cpcnServiceFeign.withDrawal(withDrawalDto, SecurityConstants.FROM_IN);
//        if (r3.isFail() || r3.getData() == null) {
//            //TODO 下单失败 回退资金  冻结转可用
//            log.info("下单失败,回退资金,冻结转可用:资金流水号{},账簿号{}",orderLogFund.getOrderId(),bookQueryRespDto.getBookNo());
//            dealError(orderLogFund,bookQueryRespDto);
//            throw new BusinessProcessFailException(OrderPayDealError.GALLERY_ORDER_FAIL.getCode(), r3.getMsg());
//        }
//        WithDrawalResDto result = r3.getData();
//        switch (result.getStatus()) {
//            case "20":
//                // 处理中
//                log.info("下单成功，通道处理中，通道回执:{}",result);
//                processing(result.getResponseCode(), result.getResponseMessage(), orderLogFund, orderLogGallery);
//                break;
//            case "40":
//                // 处理失败
//                log.info("下单成功，通道处理失败，通道回执:{}",result);
//                dealFailed(result.getResponseCode(), result.getResponseMessage(), orderLogFund, orderLogGallery,bookQueryRespDto);
//                break;
//            default:
//                // 未知情况
//                break;
//        }
//    }
//
//    private void processing(String responseCode, String responseMessage, OrderLogFundDto orderLogFund, GalleryCreateReqDto orderLogGallery) {
//        // 更新通道流水状态
//        GalleryLogUpdateReqDto galleryLogUpdateReqDto = new GalleryLogUpdateReqDto();
//        galleryLogUpdateReqDto.setGalleryOrderId(orderLogGallery.getOrderId());
//        // 支付中
//        galleryLogUpdateReqDto.setTrxStatus("2");
//        galleryLogUpdateReqDto.setRespCode(responseCode);
//        galleryLogUpdateReqDto.setRespMsg(responseMessage);
//        R r1 = chydanOrderFeign.galleryLogUpdate(galleryLogUpdateReqDto);
//        // 更新充值订单状态
//        orderLogFund.setOrderStatus("1");
//        orderLogFund.setOrderStatusDesc("处理中");
//		OrderLogFund orderLogFund1 = BeanUtils.copyProperties(orderLogFund, OrderLogFund.class);
//		R<Boolean> r2 = chydanOrderFeign.updateOrderLogFund(orderLogFund1);
//        if (r2.isFail() || !r2.getData()) {
//            throw new UnknownException(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(), r2.getMsg());
//        }
//    }
//
//    private void dealFailed(String responseCode, String responseMessage, OrderLogFundDto orderLogFund, GalleryCreateReqDto orderLogGallery, BookQueryRespDto bookQueryRespDto) {
//        // 更新通道流水状态
//        GalleryLogUpdateReqDto galleryLogUpdateReqDto = new GalleryLogUpdateReqDto();
//        galleryLogUpdateReqDto.setGalleryOrderId(orderLogGallery.getOrderId());
//        // 支付失败
//        galleryLogUpdateReqDto.setTrxStatus("4");
//        galleryLogUpdateReqDto.setRespCode(responseCode);
//        galleryLogUpdateReqDto.setRespMsg(responseMessage);
//        R r1 = chydanOrderFeign.galleryLogUpdate(galleryLogUpdateReqDto);
//        // 更新提现订单状态
//        orderLogFund.setOrderStatus("6");
//        orderLogFund.setOrderStatusDesc("已失败");
//		OrderLogFund orderLogFund1 = BeanUtils.copyProperties(orderLogFund, OrderLogFund.class);
//        R<Boolean> r2 = chydanOrderFeign.updateOrderLogFund(orderLogFund1);
//        if (r2.isFail() || !r2.getData()) {
//            throw new UnknownException(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(), r2.getMsg());
//        }
//        // 调用账户中心回退资金
//        dealError(orderLogFund,bookQueryRespDto);
//    }
//
//
//    private WithDrawalDto packRechargeDto(GalleryCreateRespDto data, GalleryCreateReqDto galleryCreateReqDto, OrderLogFundDto content) {
//        return WithdrawDtoBuilder.instance().txSN(data.getGalleryOrderId())
//                .userID(galleryCreateReqDto.getPyerId())
//                .bindingTxSN(content.getBkAcctId())
//                .arrivalType(StringUtils.equals(content.getReserve1(), "0") ? "20" : "10")
//                .amount(galleryCreateReqDto.getAmt())
//                .build();
//    }
//
//    private GalleryCreateReqDto packOrderLogGallery(OrderLogFundDto orderLogFund, BookQueryRespDto bookQueryRespDto) {
//        GalleryCreateReqDtoBuilder builder = GalleryCreateReqDtoBuilder.initWithdraw(orderLogFund);
//        builder.setPyerId(bookQueryRespDto.getOutUserId());
//        builder.setPyerName(bookQueryRespDto.getAcctName());
//        builder.setPyeeId(bookQueryRespDto.getOutUserId());
//        builder.setPyeeName(bookQueryRespDto.getAcctName());
//        return builder.build();
//    }
//
//    private void dealError(OrderLogFundDto orderLogFund, BookQueryRespDto bookQueryRespDto) {
//        log.info("通道处理失败，资金回退");
//        TransElecDto transElecDto=pack(orderLogFund,bookQueryRespDto);
//        R rr=chydanOrderFeign.transElecBook(transElecDto, SecurityConstants.FROM_IN);
//        if (rr.isFail() || rr.getData()==null) {
//            throw new UnknownException(SystemError.UNKNOWN_ERROR.getCode(),"资金回退失败！");
//        }
//        orderLogFund.setOrderStatus("6");
//        orderLogFund.setOrderStatusDesc("已失败");
//		OrderLogFund orderLogFund1 = BeanUtils.copyProperties(orderLogFund, OrderLogFund.class);
//        R<Boolean> r = chydanOrderFeign.updateOrderLogFund(orderLogFund1);
//        if (r.isFail() || !r.getData()) {
//            throw new UnknownException(OrderPayDealError.ORDER_UPDATE_FAIL.getCode(), r.getMsg());
//        }
//    }
//
//    /**
//     * 组装回退资金入参
//     * @param orderLogFund
//     * @param bookQueryRespDto
//     * @return
//     */
//    private TransElecDto pack(OrderLogFundDto orderLogFund, BookQueryRespDto bookQueryRespDto) {
//        TransElecDto condition = new TransElecDto();
//        condition.setBlngSrcTp(orderLogFund.getBlngSrcTp());
//        condition.setBlngSrcId(orderLogFund.getBlngSrcId());
//        condition.setGalleryId(bookQueryRespDto.getGalleryId());
//        condition.setBookType(orderLogFund.getBookType());
//        condition.setTransType("1");//划转类型 冻结转可用
//        condition.setTransAmt(orderLogFund.getActionAmt().toString());
//        return condition;
//    }
//}
